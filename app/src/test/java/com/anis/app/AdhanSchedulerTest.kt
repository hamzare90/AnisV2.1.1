package com.anis.app

import com.anis.app.alarm.AdhanScheduler
import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** The alarm rules are plain functions, so they are tested without an AlarmManager. */
class AdhanSchedulerTest {

    private val zone = ZoneId.of("Africa/Casablanca")
    private val date = LocalDate.of(2026, 12, 19)

    private fun times() = listOf(
        PrayerTimeEntry(Prayer.FAJR, ZonedDateTime.of(2026, 12, 19, 6, 0, 0, 0, zone)),
        PrayerTimeEntry(Prayer.SUNRISE, ZonedDateTime.of(2026, 12, 19, 7, 30, 0, 0, zone)),
        PrayerTimeEntry(Prayer.DHUHR, ZonedDateTime.of(2026, 12, 19, 12, 28, 0, 0, zone)),
        PrayerTimeEntry(Prayer.ASR, ZonedDateTime.of(2026, 12, 19, 15, 7, 0, 0, zone)),
        PrayerTimeEntry(Prayer.MAGHRIB, ZonedDateTime.of(2026, 12, 19, 17, 25, 0, 0, zone)),
        PrayerTimeEntry(Prayer.ISHA, ZonedDateTime.of(2026, 12, 19, 18, 49, 0, 0, zone))
    )

    @Test
    fun onlyPrayersThatAreOnAndAheadRing() {
        val now = ZonedDateTime.of(2026, 12, 19, 12, 0, 0, 0, zone)
        val settings = UserSettings(adhanPrayers = setOf("fajr", "dhuhr", "maghrib"))
        val ring = AdhanScheduler.ringable(times(), settings, now).map { it.prayer }
        // Fajr has passed, sunrise never rings, and asr/isha are switched off.
        assertEquals(listOf(Prayer.DHUHR, Prayer.MAGHRIB), ring)
    }

    @Test
    fun allFivePrayersRingByDefault() {
        val now = ZonedDateTime.of(2026, 12, 19, 0, 30, 0, 0, zone)
        val ring = AdhanScheduler.ringable(times(), UserSettings(), now).map { it.prayer }
        assertEquals(listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA), ring)
    }

    @Test
    fun requestCodesAreStableAndUnique() {
        val a = AdhanScheduler.requestCode(date, Prayer.FAJR)
        val b = AdhanScheduler.requestCode(date, Prayer.FAJR)
        assertEquals("re-booking the same prayer must reuse its code", a, b)
        val codes = Prayer.entries.map { AdhanScheduler.requestCode(date, it) }
        assertEquals("every prayer needs its own alarm", codes.size, codes.toSet().size)
        val nextDay = Prayer.entries.map { AdhanScheduler.requestCode(date.plusDays(1), it) }
        assertTrue("a different day must not collide", codes.intersect(nextDay.toSet()).isEmpty())
    }

    @Test
    fun clearingLocationCoversTheCurrentAndPreviousAlarmWindow() {
        assertEquals(
            listOf(date.minusDays(2), date.minusDays(1), date, date.plusDays(1), date.plusDays(2)),
            AdhanScheduler.alarmDatesToClear(date)
        )
    }
}
