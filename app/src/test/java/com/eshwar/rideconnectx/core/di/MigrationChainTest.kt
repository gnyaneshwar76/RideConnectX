package com.eshwar.rideconnectx.core.di

import org.junit.Assert.assertEquals
import org.junit.Test

/** M27: a missing step crashes every upgrading install on first open. LatestMigrationTest checks the last step on a device. */
class MigrationChainTest {
    @Test
    fun `migrations go from 1 upwards with no gap`() {
        val steps = DatabaseModule.ALL_MIGRATIONS.map { it.startVersion to it.endVersion }
        assertEquals((1 until steps.size + 1).map { it to it + 1 }, steps)
    }
}
