package com.eshwar.rideconnectx.domain.model

import java.util.concurrent.TimeUnit

/**
 * Everything the Service screen needs to answer "when is my next service?".
 *
 * All of it is computed from the rider's own service records plus the odometer
 * the scooter reports. Nothing here comes off the vehicle directly — the
 * cluster does not transmit a service counter — so [hasBaseline] says plainly
 * whether there is enough information to be talking about a next service at all.
 */
data class ServiceStatus(
    /** Odometer at the last recorded service, or null if there is none. */
    val lastServiceOdometerKm: Int? = null,
    /** Date of the last recorded service, epoch millis, or null. */
    val lastServiceAt: Long? = null,
    /** The most recent odometer reading the app has seen, 0 if never. */
    val currentOdometerKm: Int = 0,
    val intervalKm: Int = 3_000,
    val intervalDays: Int = 90,
    /** Reminder distance the rider chose (100/200/500 km); 0 = the old rule, 10% of the interval. */
    val remindBeforeKm: Int = 0,
) {
    /** Without a service record there is no baseline to count from. */
    val hasBaseline: Boolean get() = lastServiceOdometerKm != null && lastServiceAt != null

    /** Odometer reading the next service is due at. */
    val dueAtKm: Int? get() = lastServiceOdometerKm?.plus(intervalKm)

    /** Epoch millis the next service is due by. */
    val dueByMillis: Long?
        get() = lastServiceAt?.plus(TimeUnit.DAYS.toMillis(intervalDays.toLong()))

    /** Kilometres left, negative once overdue. Null when unknown. */
    val remainingKm: Int?
        get() {
            val due = dueAtKm ?: return null
            if (currentOdometerKm <= 0) return null
            return due - currentOdometerKm
        }

    /** Days left, negative once overdue. Null when unknown. */
    val remainingDays: Int?
        get() {
            val due = dueByMillis ?: return null
            val delta = due - System.currentTimeMillis()
            // Truncating toward zero would call a service due in 20 hours
            // "0 days left" and one 20 hours overdue the same. Round away.
            return Math.ceil(delta.toDouble() / TimeUnit.DAYS.toMillis(1)).toInt()
        }

    /**
     * How far through the interval the rider is, 0f..1f, taking whichever of
     * distance and time is further along — the service is due on the first of
     * the two, so the bar must show the nearer one.
     */
    val progress: Float
        get() {
            val byKm = lastServiceOdometerKm?.let { last ->
                if (currentOdometerKm <= 0) null
                else (currentOdometerKm - last).toFloat() / intervalKm
            }
            val byTime = lastServiceAt?.let { last ->
                val elapsed = System.currentTimeMillis() - last
                elapsed.toFloat() / TimeUnit.DAYS.toMillis(intervalDays.toLong())
            }
            val worst = listOfNotNull(byKm, byTime).maxOrNull() ?: 0f
            return worst.coerceIn(0f, 1f)
        }

    val isOverdue: Boolean
        get() = (remainingKm?.let { it <= 0 } ?: false) ||
            (remainingDays?.let { it <= 0 } ?: false)

    /** Due soon enough to warn about: within the chosen km, or 90% of the days; without a choice, 10% of the interval. */
    val isDueSoon: Boolean
        get() {
            if (isOverdue) return false
            val km = remainingKm
            if (remindBeforeKm <= 0 || km == null) return progress >= 0.9f
            val byTime = lastServiceAt?.let {
                (System.currentTimeMillis() - it).toFloat() / TimeUnit.DAYS.toMillis(intervalDays.toLong())
            } ?: 0f
            return km <= remindBeforeKm || byTime >= 0.9f
        }
}

/**
 * One row of the Upcoming Tasks list, with how far it is away.
 *
 * Was an enum of exactly four items, which is why the list could not be edited.
 * The rider's tasks live in the `service_tasks` table now; this is the view of
 * one of them with its distance worked out.
 */
data class UpcomingTask(
    val id: Long,
    val label: String,
    val everyKm: Int,
    /** Kilometres until this item is due; negative when overdue. Null if unknown. */
    val remainingKm: Int?,
) {
    val isOverdue: Boolean get() = remainingKm != null && remainingKm <= 0
}

/** A ready service plan for one kind of vehicle, so the rider types nothing. */
data class ModelServicePlan(val intervalKm: Int, val intervalDays: Int, val tasks: List<Pair<String, Int>>) {
    companion object {
        private val SCOOTER = ModelServicePlan(
            3_000, 90,
            listOf(
                "Engine Oil" to 3_000, "Air Filter" to 6_000, "Brake Inspection" to 3_000,
                "Tyre Pressure & Tread" to 3_000, "Spark Plug" to 6_000, "Drive Belt" to 12_000,
            ),
        )

        // shortcut: motorcycle and electric intervals are typical values, not checked against the owner's manual; confirm before relying on them.
        private val MOTORCYCLE = ModelServicePlan(
            6_000, 180,
            listOf(
                "Engine Oil" to 6_000, "Air Filter" to 12_000, "Brake Inspection" to 6_000,
                "Tyre Pressure & Tread" to 6_000, "Spark Plug" to 12_000, "Chain Clean & Lube" to 1_000,
            ),
        )

        private val ELECTRIC = ModelServicePlan(
            6_000, 180,
            listOf("Brake Inspection" to 6_000, "Tyre Pressure & Tread" to 3_000, "Battery & Charger Check" to 6_000),
        )

        /**
         * The plan for the rider's saved model; [live] (the connected scooter) only when no model is saved.
         * A rider's own model must not change with whichever scooter happens to be connected (M20).
         */
        fun forVehicle(vehicleId: String?, live: com.eshwar.rideconnectx.domain.ClusterFamily): ModelServicePlan {
            val code = VehicleCatalog.byId(vehicleId)?.nameCodes?.firstOrNull() ?: return forFamily(live)
            // profileFor reads characters 1-4 of a device name; a catalogue prefix ("CS0", "CE") is padded.
            return forFamily(com.eshwar.rideconnectx.domain.ProtocolEngine.profileFor("S" + code.padEnd(4, '0') + "0").family)
        }

        /** Scooters (also TFT petrol, and unknown names) get the Access plan, the maker's own schedule. */
        fun forFamily(family: com.eshwar.rideconnectx.domain.ClusterFamily): ModelServicePlan = when (family) {
            com.eshwar.rideconnectx.domain.ClusterFamily.MOTORCYCLE -> MOTORCYCLE
            com.eshwar.rideconnectx.domain.ClusterFamily.ELECTRIC -> ELECTRIC
            else -> SCOOTER
        }
    }
}

/** A task is named, not numbered: "3000" in the name field was a distance typed in the wrong place. */
fun isValidTaskName(label: String): Boolean = FieldRules.isValidTaskName(label)
