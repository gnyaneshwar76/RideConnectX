package com.eshwar.rideconnectx

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eshwar.rideconnectx.core.di.DatabaseModule
import com.eshwar.rideconnectx.data.local.db.RideDatabase
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M27: an install one version behind runs the newest migration, and Room checks the
 * result against the entities (it throws when they differ). Uses its own file name.
 */
@RunWith(AndroidJUnit4::class)
class LatestMigrationTest {
    @Test
    fun upgradeFromPreviousVersionOpensCleanly() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test.db"
        ctx.deleteDatabase(name)
        fun open() = Room.databaseBuilder(ctx, RideDatabase::class.java, name)
            .addMigrations(*DatabaseModule.ALL_MIGRATIONS).build()

        val db = open()
        val current = db.openHelper.writableDatabase.version
        db.openHelper.writableDatabase.execSQL("PRAGMA user_version = ${current - 1}")
        db.close()

        val upgraded = open()
        assertEquals(current, upgraded.openHelper.writableDatabase.version)
        upgraded.close()
        ctx.deleteDatabase(name)
    }
}
