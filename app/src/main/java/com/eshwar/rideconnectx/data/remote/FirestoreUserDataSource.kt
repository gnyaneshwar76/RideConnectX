package com.eshwar.rideconnectx.data.remote

import com.eshwar.rideconnectx.domain.model.LoginEntry
import com.eshwar.rideconnectx.domain.model.LoginHistory
import com.eshwar.rideconnectx.domain.model.UserSession
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cloud copy of everything that should follow a rider between devices.
 *
 * Schema:
 *   users/{uid}
 *     profile      { name, email, photoUrl, loginMethod, createdAt, lastLoginAt }
 *     settings     { theme, units, voiceGuidance, autoConnect }   (old accounts only; no longer written)
 *     scooter      { vehicleId, vehicleName, colorId, colorName, lastReadings }
 *     preferences  { mapType, avoidTolls, avoidHighways, notifications }   (old accounts only; no longer written)
 *   users/{uid}/favorites/{placeId}   (not used; rules refuse new ones)
 *   users/{uid}/rides/{r0..r9}   (kept GPS rides, max 10)
 *   users/{uid}/logins/{l0..l9}  (recent sign-ins: fixed slots, the oldest is overwritten)
 *
 * Profile fields live in maps on the user document rather than sub-documents so
 * a single read restores the whole account. Favorites and rides grow unbounded,
 * so they are subcollections.
 */
@Singleton
class FirestoreUserDataSource @Inject constructor(
    /** Null when the build has no google-services.json: every call then reports offline. */
    private val dbOrNull: FirebaseFirestore?,
) : com.eshwar.rideconnectx.data.repository.RideCloud {
    @Volatile private var current: FirebaseFirestore? = dbOrNull
    private val db: FirebaseFirestore
        get() = current ?: throw CloudNotConfiguredException()

    /**
     * Erases the offline copy of the account (sign-out, account delete): terminate,
     * then clearPersistence, then a fresh instance so later calls still work.
     * Never throws; the cache is best effort.
     */
    suspend fun clearLocalCache() {
        val old = current ?: return
        runCatching {
            old.terminate().await()
            old.clearPersistence().await()
        }
        current = runCatching { com.eshwar.rideconnectx.core.di.FirebaseModule.newFirestore() }.getOrNull()
    }

    /**
     * Waits (at most [waitMs]) until every queued write has reached the server, so that
     * [clearLocalCache] does not throw away an edit made just before sign-out (M14).
     * True when confirmed; false offline or on timeout (those edits are lost with the cache).
     */
    suspend fun flushPendingWrites(waitMs: Long = 3_000L): Boolean =
        runCatching { current?.waitForPendingWrites()?.awaitBounded(waitMs) }.isSuccess

    private companion object {
        // Writes wait at most 8 s (see awaitBounded): Firestore queues them offline.
        const val USERS = "users"
        const val FAVORITES = "favorites"
        const val RIDES = "rides"
        const val LOGINS = "logins"

        const val PROFILE = "profile"
        const val SETTINGS = "settings"
        const val SCOOTER = "scooter"
        const val PREFERENCES = "preferences"
        val RIDE_SLOTS = (0 until 10).map { "r$it" }
        val LOGIN_SLOTS = LoginSlots.ALL
    }

    private fun userDoc(uid: String) = db.collection(USERS).document(uid)

    /** Null when the read failed (offline), which is not the same as "no account". */
    suspend fun exists(uid: String): Boolean? =
        runCatching { userDoc(uid).get().awaitBounded().exists() }.getOrNull()

    /** Called on first sign-in. Seeds defaults without overwriting anything later. */
    suspend fun createUser(session: UserSession): Result<Unit> = runCatching {
        userDoc(session.uid).set(
            mapOf(
                PROFILE to mapOf(
                    "name" to session.name,
                    "email" to session.email,
                    "photoUrl" to session.photoUrl,
                    "loginMethod" to session.method.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastLoginAt" to FieldValue.serverTimestamp(),
                ),
                // No invented settings or preferences any more: nothing read them (L5).
                SCOOTER to emptyMap<String, Any>(),
            )
        ).awaitBounded()
    }

    /** Called on every subsequent sign-in. Merges, so nothing is lost. */
    suspend fun touchLogin(session: UserSession): Result<Unit> = runCatching {
        userDoc(session.uid).set(
            mapOf(
                PROFILE to mapOf(
                    "name" to session.name,
                    "email" to session.email,
                    "photoUrl" to session.photoUrl,
                    "loginMethod" to session.method.name,
                    "lastLoginAt" to FieldValue.serverTimestamp(),
                )
            ),
            SetOptions.merge(),
        ).awaitBounded()
    }

    /** One read that restores the whole account after a fresh install. */
    suspend fun fetchUser(uid: String): Result<Map<String, Any>?> = runCatching {
        userDoc(uid).get().awaitBounded().data
    }

    /** Merges individual profile fields, e.g. the rider name and city. */
    suspend fun updateProfileFields(uid: String, fields: Map<String, Any?>): Result<Unit> =
        runCatching {
            userDoc(uid).set(mapOf(PROFILE to fields), SetOptions.merge()).awaitBounded()
        }

    suspend fun updateSettings(uid: String, settings: Map<String, Any>): Result<Unit> =
        runCatching {
            userDoc(uid).set(mapOf(SETTINGS to settings), SetOptions.merge()).awaitBounded()
        }

    suspend fun updateScooter(uid: String, scooter: Map<String, Any?>): Result<Unit> =
        runCatching {
            userDoc(uid).set(mapOf(SCOOTER to scooter), SetOptions.merge()).awaitBounded()
        }

    suspend fun updatePreferences(uid: String, preferences: Map<String, Any>): Result<Unit> =
        runCatching {
            userDoc(uid).set(mapOf(PREFERENCES to preferences), SetOptions.merge()).awaitBounded()
        }

    suspend fun addFavorite(uid: String, placeId: String, place: Map<String, Any>): Result<Unit> =
        runCatching {
            userDoc(uid).collection(FAVORITES).document(placeId).set(place).awaitBounded()
        }

    suspend fun removeFavorite(uid: String, placeId: String): Result<Unit> = runCatching {
        userDoc(uid).collection(FAVORITES).document(placeId).delete().awaitBounded()
    }

    suspend fun fetchFavorites(uid: String): Result<List<Map<String, Any>>> = runCatching {
        userDoc(uid).collection(FAVORITES).get().awaitBounded().documents.mapNotNull { it.data }
    }

    // Ride cloud: fixed doc ids r0..r9 (the rules refuse any other id, so max 10 rides).
    // With no FirebaseApp, db throws inside runCatching and each call soft-fails.
    override suspend fun fetchRideSlots(uid: String): Result<Map<String, Long>> = runCatching {
        userDoc(uid).collection(RIDES)
            .whereIn(com.google.firebase.firestore.FieldPath.documentId(), RIDE_SLOTS)
            .get().awaitBounded().documents
            .mapNotNull { d -> d.getLong("startedAt")?.let { d.id to it } }.toMap()
    }

    override suspend fun fetchRides(uid: String): Result<Map<String, Map<String, Any?>>> = runCatching {
        userDoc(uid).collection(RIDES)
            .whereIn(com.google.firebase.firestore.FieldPath.documentId(), RIDE_SLOTS)
            .get().awaitBounded().documents.associate { it.id to (it.data ?: emptyMap()) }
    }

    override suspend fun createRideInSlot(uid: String, slot: String, ride: Map<String, Any>): Result<Unit> =
        runCatching {
            require(slot in RIDE_SLOTS)
            userDoc(uid).collection(RIDES).document(slot).set(ride).awaitBounded()
            Unit
        }.recoverCatching { e ->
            // Rules refusal (or a slot already taken): told apart from a dropped connection so the sync can go on (M13).
            val code = (e as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
            throw if (code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                code == com.google.firebase.firestore.FirebaseFirestoreException.Code.INVALID_ARGUMENT
            ) com.eshwar.rideconnectx.data.repository.CloudRefusedException(e) else e
        }

    override suspend fun deleteRideSlot(uid: String, slot: String): Result<Unit> = runCatching {
        require(slot in RIDE_SLOTS)
        userDoc(uid).collection(RIDES).document(slot).delete().awaitBounded()
    }

    /**
     * One sign-in record ([LoginHistory.record] plus the server time) written into one of
     * the fixed slots l0..l9: a free one, else the oldest is overwritten (the rules accept
     * no other id, so the account can never hold more than 10). Records from old versions
     * (auto ids) are deleted. Needs the network: nothing is queued.
     */
    suspend fun recordLogin(uid: String, record: Map<String, String>): Result<Unit> = runCatching {
        val logins = userDoc(uid).collection(LOGINS)
        val ids = logins.orderBy("time", Query.Direction.DESCENDING).get().awaitBounded().documents.map { it.id }
        logins.document(LoginSlots.pick(ids)).set(record + ("time" to FieldValue.serverTimestamp())).awaitBounded()
        ids.filter { it !in LOGIN_SLOTS }.forEach { logins.document(it).delete().awaitBounded() }
    }

    suspend fun fetchLogins(uid: String): Result<List<LoginEntry>> = runCatching {
        userDoc(uid).collection(LOGINS)
            .orderBy("time", Query.Direction.DESCENDING).limit(LoginHistory.KEEP.toLong())
            .get().awaitBounded().documents.map { d ->
                LoginEntry(
                    timeMillis = d.getTimestamp("time")?.toDate()?.time ?: 0L,
                    method = d.getString("method").orEmpty(),
                    device = d.getString("device").orEmpty(),
                    android = d.getString("android").orEmpty(),
                    app = d.getString("app").orEmpty(),
                )
            }
    }

    /** "Sign out all other phones": phones that signed in before [authTime] (seconds) are refused by the rules. */
    suspend fun setNotBefore(uid: String, authTime: Long): Result<Unit> = runCatching {
        sessionDoc(uid).set(mapOf("notBefore" to authTime)).awaitBounded()
        Unit
    }

    /** Null when no phone was ever signed out, or it cannot be read now. Server only: a cached value could be old. */
    suspend fun fetchNotBefore(uid: String): Long? = runCatching {
        sessionDoc(uid).get(com.google.firebase.firestore.Source.SERVER).awaitBounded().getLong("notBefore")
    }.getOrNull()

    private fun sessionDoc(uid: String) = userDoc(uid).collection("meta").document("session")

    /**
     * Deletes the account's cloud data. Firestore does not cascade: deleting
     * users/{uid} alone left favorites and rides behind, orphaned but still
     * stored. Subcollections go first, in batches under Firestore's 500-write
     * limit, then the document itself. Safe to repeat if interrupted.
     */
    suspend fun deleteUser(uid: String): Result<Unit> = runCatching {
        for (sub in listOf(FAVORITES, RIDES, LOGINS)) {
            userDoc(uid).collection(sub).get().awaitBounded().documents.chunked(400).forEach { chunk ->
                db.batch().apply { chunk.forEach { delete(it.reference) } }.commit().awaitBounded()
            }
        }
        // Allowed to fail: rules published before this document existed refuse it.
        runCatching { sessionDoc(uid).delete().awaitBounded() }
        userDoc(uid).delete().awaitBounded()
    }
}

/** Which of the fixed login slots the next sign-in record goes into. */
internal object LoginSlots {
    val ALL = (0 until 10).map { "l$it" }

    /** [idsNewestFirst] = the existing record ids. A free slot if there is one, else the oldest slot used. */
    fun pick(idsNewestFirst: List<String>): String {
        val used = idsNewestFirst.filter { it in ALL }
        return ALL.firstOrNull { it !in used } ?: used.last()
    }
}

private class Boxed<T>(val value: T)

/**
 * await() that gives up after 8 s and reports "no connection" as an
 * [IOException], so callers can tell offline from a real refusal.
 * The result is boxed: a write is a Task<Void> whose result is null, and a
 * missing document's data is null; neither is a timeout.
 */
internal suspend fun <T> Task<T>.awaitBounded(waitMs: Long = 8_000L): T {
    try {
        val box = withTimeoutOrNull(waitMs) { Boxed(await()) } ?: throw IOException("Timed out waiting for the cloud")
        return box.value
    } catch (e: FirebaseFirestoreException) {
        if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
            e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
        ) throw IOException(e)
        throw e
    }
}
