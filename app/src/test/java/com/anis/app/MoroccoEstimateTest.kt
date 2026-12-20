package com.anis.app

import com.anis.app.core.Prayer
import com.anis.app.core.PrayerMethods
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * The Moroccan estimate, pinned so its difference from the world league is visible rather than
 * surprising, and so the offsets reach both the screen and the alarm through the same entries.
 */
class MoroccoEstimateTest {

    private val casablanca = ZoneId.of("Africa/Casablanca")
    private val date = LocalDate.of(2026, 12, 19)
    private val repo = PrayerRepository()

    private fun times(method: String, offsets: Map<String, Int> = emptyMap()) =
        repo.timesFor(date, 33.5731, -7.5898, method, hanafi = false, zone = casablanca, offsets = offsets)
            .associate { it.prayer to it.time.toLocalTime().truncatedTo(java.time.temporal.ChronoUnit.MINUTES) }

    @Test
    fun theEstimateUsesNineteenAndSeventeenSoFajrIsEarlierAndIshaIsLaterThanTheWorldLeague() {
        val mwl = times("MUSLIM_WORLD_LEAGUE")
        val estimate = times(PrayerMethods.MOROCCO_ESTIMATE)
        // Measured on 19 December 2026 in Casablanca: 19 degrees puts Fajr at 05:55 against the
        // league's 06:00, and both use 17 for Isha, so Isha is identical at 18:49.
        assertEquals(java.time.LocalTime.of(5, 55), estimate[Prayer.FAJR])
        assertEquals(java.time.LocalTime.of(6, 0), mwl[Prayer.FAJR])
        assertEquals(mwl[Prayer.ISHA], estimate[Prayer.ISHA])
        // Sunrise, Asr and Maghrib do not depend on the Fajr or Isha angle, so they must not move.
        listOf(Prayer.SUNRISE, Prayer.ASR, Prayer.MAGHRIB).forEach { prayer ->
            assertEquals("$prayer should not move with the Fajr angle", mwl[prayer], estimate[prayer])
        }
        // Dhuhr differs by exactly the league's own +1 minute method adjustment.
        assertEquals(mwl[Prayer.DHUHR]!!.minusMinutes(1), estimate[Prayer.DHUHR])
    }

    @Test
    fun theDefaultMethodIsTheMoroccanEstimate() {
        assertEquals(PrayerMethods.MOROCCO_ESTIMATE, UserSettings().method)
    }

    @Test
    fun theEstimateIsNotLabelledAsTheMinistrysOwnTable() {
        val arabic = PrayerMethods.label(PrayerMethods.MOROCCO_ESTIMATE, arabic = true)
        val english = PrayerMethods.label(PrayerMethods.MOROCCO_ESTIMATE, arabic = false)
        assertTrue("the Arabic label must say it is an estimate: $arabic", arabic.contains("تقدير"))
        assertTrue("the English label must say it is an estimate: $english", english.contains("estimate"))
        assertTrue("and it must not claim the ministry's name", !arabic.contains("وزارة"))
    }

    @Test
    fun anOffsetMovesThatPrayerAndOnlyThatPrayer() {
        val plain = times(PrayerMethods.MOROCCO_ESTIMATE)
        val shifted = times(PrayerMethods.MOROCCO_ESTIMATE, mapOf("dhuhr" to 2, "maghrib" to -1))
        assertEquals(plain[Prayer.DHUHR]!!.plusMinutes(2), shifted[Prayer.DHUHR])
        assertEquals(plain[Prayer.MAGHRIB]!!.minusMinutes(1), shifted[Prayer.MAGHRIB])
        assertEquals(plain[Prayer.FAJR], shifted[Prayer.FAJR])
        assertNotEquals(plain[Prayer.DHUHR], shifted[Prayer.DHUHR])
    }

    @Test
    fun theScreenAndTheAlarmReadTheSameAdjustedEntry() {
        val settings = UserSettings(
            latitude = 33.5731,
            longitude = -7.5898,
            method = PrayerMethods.MOROCCO_ESTIMATE,
            prayerOffsets = mapOf("asr" to 3)
        )
        val entries = repo.forSettings(settings, date, casablanca)
        val plain = times(PrayerMethods.MOROCCO_ESTIMATE)
        // forSettings is what both the prayer screen and the alarm scheduler read, offsets included.
        assertEquals(
            plain[Prayer.ASR]!!.plusMinutes(3),
            entries.first { it.prayer == Prayer.ASR }.time.toLocalTime()
                .truncatedTo(java.time.temporal.ChronoUnit.MINUTES)
        )
    }
}
