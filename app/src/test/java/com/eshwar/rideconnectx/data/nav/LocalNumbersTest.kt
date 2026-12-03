package com.eshwar.rideconnectx.data.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** H5: Maps in another language must still give the distance (turn comes from the arrow icon). */
class LocalNumbersTest {

    @Test
    fun `english text is left exactly as it is`() {
        assertEquals("400 m · Turn left", LocalNumbers.ascii("400 m · Turn left"))
    }

    @Test
    fun `hindi devanagari digits and units`() {
        assertEquals("500 m", LocalNumbers.ascii("५०० मी"))
        assertEquals("1.2 km", LocalNumbers.ascii("१.२ किमी"))
        assertEquals("300 m", LocalNumbers.ascii("३०० मीटर"))
    }

    @Test
    fun `telugu, arabic and russian`() {
        assertEquals("200 m", LocalNumbers.ascii("౨౦౦ మీ"))
        assertEquals("1.5 km", LocalNumbers.ascii("١٫٥ كم"))
        assertEquals("800 m", LocalNumbers.ascii("800 м"))
        assertEquals("2 km", LocalNumbers.ascii("2 км"))
    }

    @Test
    fun `a unit letter inside a longer word is not a unit`() {
        // Russian "мин" (minutes) and Hindi "मील" (miles) must not become metres.
        assertEquals("5 мин", LocalNumbers.ascii("5 мин"))
        assertEquals("3 मील", LocalNumbers.ascii("३ मील"))
    }

    @Test
    fun `a hindi frame now reads its distance`() {
        val title = LocalNumbers.ascii("५०० मी")
        assertEquals(500, MapsNotificationParser.distanceToMetres(title))
        assertNotNull(MapsNotificationParser.parse(title = title, text = "बाएं मुड़ें", iconCode = 1))
    }
}
