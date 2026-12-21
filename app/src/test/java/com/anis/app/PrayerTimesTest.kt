package com.anis.app

import com.anis.app.core.Prayer
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.prayer.prayerTimes
import com.anis.app.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * The state the Home hero and the Prayer list both read. Pure: a fixed instant and fixed settings in,
 * one predictable state out, so the countdown, the rollover and the offsets are checked without a
 * device or a clock.
 */
class PrayerTimesTest {

    private val repo = PrayerRepository()
    private val casablanca = ZoneId.of("Africa/Casablanca")
    private val casablancaSettings = UserSettings(
        latitude = 33.5731,
        longitude = -7.5898,
        city = "الدار البيضاء"
    )

    private fun at(hour: Int, minute: Int = 0): ZonedDateTime =
        ZonedDateTime.of(2026, 12, 21, hour, minute, 0, 0, casablanca)

    @Test
    fun withNoLocationThereAreNoTimesToShow() {
        val state = prayerTimes(UserSettings(), at(10), repo)
        assertFalse(state.hasLocation)
        assertTrue(state.entries.isEmpty())
        assertEquals(null, state.next)
        assertEquals(0L, state.remaining.seconds)
    }

    @Test
    fun theNextPrayerIsTheFirstOneStillToCome() {
        val state = prayerTimes(casablancaSettings, at(10), repo)
        assertTrue(state.hasLocation)
        assertEquals(6, state.entries.size)
        assertEquals(Prayer.DHUHR, state.next!!.prayer)
        assertFalse(state.nextIsTomorrow)
        assertTrue("the countdown must be positive before the prayer", state.remaining.seconds > 0)
        assertEquals(
            java.time.Duration.between(at(10), state.next!!.time),
            state.remaining
        )
    }

    @Test
    fun afterIshaTheNextPrayerIsTomorrowsFajr() {
        val state = prayerTimes(casablancaSettings, at(23), repo)
        assertEquals(Prayer.FAJR, state.next!!.prayer)
        assertTrue(state.nextIsTomorrow)
        assertEquals(at(23).toLocalDate().plusDays(1), state.next!!.time.toLocalDate())
    }

    @Test
    fun anOffsetMovesThePrayerAndTheCountdownTogether() {
        val now = at(10)
        val base = prayerTimes(casablancaSettings, now, repo)
        val shifted = prayerTimes(
            casablancaSettings.copy(prayerOffsets = mapOf("dhuhr" to 5)),
            now,
            repo
        )
        assertEquals(base.next!!.time.plusMinutes(5), shifted.next!!.time)
        assertEquals(base.remaining.plusMinutes(5), shifted.remaining)
        assertEquals(5, shifted.offsets["dhuhr"])
    }

    @Test
    fun aNegativeOffsetMovesThePrayerEarlier() {
        val now = at(10)
        val base = prayerTimes(casablancaSettings, now, repo)
        val shifted = prayerTimes(
            casablancaSettings.copy(prayerOffsets = mapOf("dhuhr" to -3)),
            now,
            repo
        )
        assertEquals(base.next!!.time.minusMinutes(3), shifted.next!!.time)
    }

    @Test
    fun theChosenMethodAndCityTravelWithTheState() {
        val state = prayerTimes(
            casablancaSettings.copy(method = "UMM_AL_QURA"),
            at(10),
            repo
        )
        assertEquals("UMM_AL_QURA", state.method)
        assertEquals("الدار البيضاء", state.city)
        // A different method is a different Fajr angle, so the times must not be the default's.
        val estimate = prayerTimes(casablancaSettings, at(10), repo)
        assertTrue(estimate.entries.first().time != state.entries.first().time)
    }
}
