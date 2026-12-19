package com.anis.app

import com.anis.app.core.Hijri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The Arabic and English date lines are built by two different formatters, so they can drift.
 * These tests fail if they ever print a different Hijri day for the same Gregorian date.
 */
class HijriTest {

    /** "١٠" -> "10" */
    private fun toLatin(digits: String): String =
        digits.map { if (it in '\u0660'..'\u0669') ('0' + (it - '\u0660')) else it }.joinToString("")

    private fun dayOf(formatted: String): String = toLatin(formatted.substringBefore(' ')).trim()

    /** The first all-digit token in the string; month names contain spaces, so split on them. */
    private fun numberIn(text: String, digits: CharRange): String =
        text.split(' ').firstOrNull { token -> token.isNotEmpty() && token.all { it in digits } } ?: ""

    @Test
    fun arabicAndEnglishAgreeOnTheSameDayForFourYears() {
        var date = LocalDate.of(2025, 1, 1)
        val end = LocalDate.of(2028, 12, 31)
        while (!date.isAfter(end)) {
            val ar = Hijri.formatAr(date)
            val en = Hijri.formatEn(date)
            assertEquals(
                "Arabic and English disagree for $date: '$ar' vs '$en'",
                dayOf(en), dayOf(ar)
            )
            assertEquals(
                "Arabic and English disagree on the year for $date: '$ar' vs '$en'",
                numberIn(en, '0'..'9'), toLatin(numberIn(ar, '\u0660'..'\u0669'))
            )
            date = date.plusDays(1)
        }
    }

    @Test
    fun arabicUsesArabicIndicDigitsOnly() {
        val ar = Hijri.formatAr(LocalDate.of(2026, 12, 19))
        assertEquals("١٠ رجب ١٤٤٨ هـ", ar)
        assertTrue("Arabic date leaked Latin digits: $ar", ar.none { it in '0'..'9' })
    }

    @Test
    fun dayOffsetMovesTheDate() {
        val today = LocalDate.of(2026, 12, 19)
        val shifted = Hijri.formatEn(today, offsetDays = 1)
        assertEquals("11 Rajab 1448 AH", shifted)
    }
}
