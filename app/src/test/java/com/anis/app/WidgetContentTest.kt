package com.anis.app

import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.widget.NextPrayerContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

/** The widget's words, checked without a launcher: the prayer, its clock time and the time left. */
class WidgetContentTest {

    private val zone = java.time.ZoneId.of("Africa/Casablanca")
    private val asr = PrayerTimeEntry(
        Prayer.ASR,
        ZonedDateTime.of(2026, 12, 19, 15, 7, 0, 0, zone)
    )

    @Test
    fun arabicNamesThePrayerAndKeepsTheClockTimeLatin() {
        val c = NextPrayerContent.of(
            label = "الصلاة القادمة · الدار البيضاء",
            remainingLabel = "متبقٍ",
            entry = asr,
            now = ZonedDateTime.of(2026, 12, 19, 14, 0, 0, 0, zone),
            arabic = true
        )
        assertEquals("العصر", c.prayer)
        assertEquals("15:07", c.time)
        assertEquals("متبقٍ 1س 07د", c.remaining)
    }

    @Test
    fun englishShowsTheSameTimeInLatinDigits() {
        val c = NextPrayerContent.of(
            label = "Next prayer · Casablanca",
            remainingLabel = "remaining",
            entry = asr,
            now = ZonedDateTime.of(2026, 12, 19, 14, 0, 0, 0, zone),
            arabic = false
        )
        assertEquals("Asr", c.prayer)
        assertEquals("15:07", c.time)
        assertEquals("remaining 1h 07m", c.remaining)
    }

    @Test
    fun aPrayerThatHasPassedCarriesNoCountdown() {
        val c = NextPrayerContent.of(
            label = "Next prayer",
            remainingLabel = "remaining",
            entry = asr,
            now = ZonedDateTime.of(2026, 12, 19, 15, 30, 0, 0, zone),
            arabic = false
        )
        assertNull(c.remaining)
    }

    @Test
    fun withoutALocationTheWidgetSaysNothingRatherThanCrashing() {
        val c = NextPrayerContent.of("Next prayer", "remaining", null, ZonedDateTime.now(), false)
        assertEquals("—", c.prayer)
        assertEquals("—", c.time)
    }
}
