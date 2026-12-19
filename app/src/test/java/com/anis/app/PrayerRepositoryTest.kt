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

    /**
     * Published references for Casablanca on 2026-12-19 (Muslim World League, 18/17 degrees):
     * aladhan.com method 3 gives Fajr 06:00, Sunrise 07:30, Dhuhr 12:27, Asr 15:07, Maghrib 17:25,
     * Isha 18:49, and timeanddate.com gives sunrise 07:29 and sunset 17:25 for that date. Casablanca
     * is GMT+0 then, so the local clock and UTC agree. Any zone regression moves these by an hour and
     * this test fails.
     */
    @Test
    fun casablancaMatchesPublishedTimes() {
        val reference = mapOf(
            Prayer.FAJR to "06:00",
            Prayer.SUNRISE to "07:30",
            Prayer.DHUHR to "12:27",
            Prayer.ASR to "15:07",
            Prayer.MAGHRIB to "17:25",
            Prayer.ISHA to "18:49"
        )
        val times = repo.timesFor(LocalDate.of(2026, 12, 19), 33.5731, -7.5898, "MUSLIM_WORLD_LEAGUE", false, casablanca)
        times.forEach { entry ->
            val expected = reference.getValue(entry.prayer)
            val got = entry.time.toLocalTime()
            val want = java.time.LocalTime.parse(expected)
            val delta = java.time.Duration.between(want, got).toMinutes()
            assertTrue(
                "${entry.prayer}: got $got, published $expected, delta ${delta}min",
                kotlin.math.abs(delta) <= 2
            )
        }
    }

    /** The same instant in another zone must move with the zone: the calculation is not pinned to one. */
    @Test
    fun timesFollowTheZoneTheyAreAskedFor() {
        val date = LocalDate.of(2026, 12, 19)
        val here = repo.timesFor(date, 33.5731, -7.5898, "MUSLIM_WORLD_LEAGUE", false, casablanca)
        val kolkata = repo.timesFor(date, 33.5731, -7.5898, "MUSLIM_WORLD_LEAGUE", false, ZoneId.of("Asia/Kolkata"))
        assertEquals(6, here.size)
        here.zip(kolkata).forEach { (a, b) ->
            val minutes = java.time.Duration.between(a.time.toInstant(), b.time.toInstant()).toMinutes()
            assertEquals("${a.prayer} should be the same instant, shown in another zone", 0L, minutes)
            // Wall clock, not the instant: ZonedDateTime arithmetic compares instants.
            assertEquals(
                330L,
                java.time.Duration.between(a.time.toLocalDateTime(), b.time.toLocalDateTime()).toMinutes()
            )
        }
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
