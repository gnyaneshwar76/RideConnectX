package com.eshwar.rideconnectx.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginSlotsTest {
    @Test fun emptyAccountUsesFirstSlot() = assertEquals("l0", LoginSlots.pick(emptyList()))

    @Test fun takesAFreeSlot() = assertEquals("l2", LoginSlots.pick(listOf("l1", "l0")))

    @Test fun oldAutoIdsDoNotUseUpSlots() = assertEquals("l0", LoginSlots.pick(listOf("Xk3fAuto1", "Xk3fAuto2")))

    @Test fun fullAccountOverwritesTheOldest() {
        // newest first, so the last slot id in the list is the oldest record
        val newestFirst = listOf("l4", "l9", "l1", "l0", "l2", "l3", "l5", "l6", "l7", "l8")
        assertEquals("l8", LoginSlots.pick(newestFirst))
    }

    @Test fun everyPickedIdIsAllowedByTheRules() {
        assertTrue(LoginSlots.ALL.all { it.matches(Regex("^l[0-9]$")) } && LoginSlots.ALL.size == 10)
    }
}
