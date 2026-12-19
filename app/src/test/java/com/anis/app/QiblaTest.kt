package com.anis.app

import com.anis.app.core.Qibla
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Known bearings to Makkah, checked against a globe rather than against the app. */
class QiblaTest {

    private fun near(actual: Double, expected: Double, tolerance: Double = 2.5) =
        assertTrue("expected about $expected, got $actual", abs(Qibla.delta(expected, actual)) <= tolerance)

    @Test
    fun bearingsForCitiesAroundTheWorld() {
        near(Qibla.bearing(33.5731, -7.5898), 93.7)   // Casablanca: east, a little south
        near(Qibla.bearing(51.5072, -0.1276), 119.0)  // London: south-east
        near(Qibla.bearing(40.7128, -74.0060), 58.0)  // New York: north-east
        near(Qibla.bearing(-6.2088, 106.8456), 295.0) // Jakarta: west-north-west
        // At the Kaaba the bearing is undefined; it only has to stay a valid angle.
        val atKaaba = Qibla.bearing(21.4225, 39.8252)
        assertTrue("bearing out of range: $atKaaba", atKaaba >= 0.0 && atKaaba < 360.0)
    }

    @Test
    fun deltaTakesTheShortWayRound() {
        assertEquals(10.0, Qibla.delta(350.0, 0.0), 0.001)
        assertEquals(-10.0, Qibla.delta(0.0, 350.0), 0.001)
        assertEquals(0.0, Qibla.delta(123.0, 123.0), 0.001)
    }

    @Test
    fun facingIsWithinFiveDegrees() {
        assertTrue(Qibla.isFacing(98.0, 33.5731, -7.5898))
        assertFalse(Qibla.isFacing(130.0, 33.5731, -7.5898))
    }
}
