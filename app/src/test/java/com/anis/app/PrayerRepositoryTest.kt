package com.anis.app

import com.anis.app.core.Prayer
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** The offline calculation has to hold without a network, so it is tested as plain arithmetic. */
class PrayerRepositoryTest {

    private val repo = PrayerRepository()
    private val casablanca = ZoneId.of("Africa/Casablanca")
    private val settings = UserSettings(
        latitude = 33.5731,
        longitude = -7.5898,
        city = "Casablanca",
        method = "MUSLIM_WORLD_LEAGUE",
        hanafi = false
    )

    @Test
    fun timesComeOutInOrderForAFullDay() {
        val times = repo.timesFor(LocalDate.of(2026, 12, 19), 33.5731, -7.5898, "MUSLIM_WORLD_LEAGUE", false, casablanca)
        assertEquals(
            listOf(Prayer.FAJR, Prayer.SUNRISE, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA),
            times.map { it.prayer }
        )
        assertEquals(6, times.size)
        times.zipWithNext().forEach { (a, b) ->
            assertTrue("${a.prayer} (${a.time}) should be before ${b.prayer} (${b.time})", a.time.isBefore(b.time))
        }
        times.forEach { assertEquals(casablanca, it.time.zone) }
    }

    @Test
    fun winterTimesAreInTheExpectedRangeForCasablanca() {
        val times = repo.timesFor(LocalDate.of(2026, 12, 19), 33.5731, -7.5898, "MUSLIM_WORLD_LEAGUE", false, casablanca)
        val byPrayer = times.associate { it.prayer to it.time.toLocalTime() }
        // Mid-December in Casablanca: Fajr near 06:0x, Dhuhr near 13:2x, Maghrib near 18:2x.
        assertTrue("fajr ${byPrayer[Prayer.FAJR]}", byPrayer.getValue(Prayer.FAJR).hour in 5..7)
        assertTrue("dhuhr ${byPrayer[Prayer.DHUHR]}", byPrayer.getValue(Prayer.DHUHR).hour in 12..14)
        assertTrue("maghrib ${byPrayer[Prayer.MAGHRIB]}", byPrayer.getValue(Prayer.MAGHRIB).hour in 17..19)
    }

    @Test
    fun nextPrayerRollsOverToTomorrowAfterIsha() {
        val lateNight = ZonedDateTime.of(2026, 12, 19, 23, 30, 0, 0, casablanca)
        val next = repo.next(settings, lateNight)
        assertEquals(Prayer.FAJR, next?.prayer)
        assertEquals(LocalDate.of(2026, 12, 20), next?.time?.toLocalDate())
    }

    @Test
    fun noLocationMeansNoTimes() {
        assertTrue(repo.forSettings(UserSettings(), LocalDate.of(2026, 12, 19), casablanca).isEmpty())
    }
}
