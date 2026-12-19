package com.anis.app

import com.anis.app.core.Hijri
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/**
 * The month page has to line up with a paper calendar. Rajab 1448 opens on Thursday 10 December 2026,
 * so day 1 sits in the Thursday column and day 10 in the Saturday column.
 */
class HijriGridTest {

    private val rajab1448 = HijrahDate.from(LocalDate.of(2026, 12, 10))

    @Test
    fun theAnchorIsRajab1448StartingOnAThursday() {
        assertEquals(1448, rajab1448.get(ChronoField.YEAR))
        assertEquals(7, rajab1448.get(ChronoField.MONTH_OF_YEAR))
        assertEquals(1, rajab1448.get(ChronoField.DAY_OF_MONTH))
        assertEquals(DayOfWeek.THURSDAY, Hijri.weekdayOf(rajab1448))
    }

    @Test
    fun columnsAreSundayFirst() {
        assertEquals(0, Hijri.column(DayOfWeek.SUNDAY))
        assertEquals(1, Hijri.column(DayOfWeek.MONDAY))
        assertEquals(4, Hijri.column(DayOfWeek.THURSDAY))
        assertEquals(6, Hijri.column(DayOfWeek.SATURDAY))
    }

    @Test
    fun theNineteenthOfDecemberTwentyTwentySixIsASaturday() {
        assertEquals(DayOfWeek.SATURDAY, LocalDate.of(2026, 12, 19).dayOfWeek)
        assertEquals(6, Hijri.column(LocalDate.of(2026, 12, 19).dayOfWeek))
    }

    @Test
    fun dayOneSitsUnderThursdayAndDayTenUnderSaturday() {
        val cells = Hijri.monthCells(rajab1448)
        val one = cells.first { it.day == 1 }
        val ten = cells.first { it.day == 10 }
        assertEquals(4, one.column)
        assertEquals(0, one.row)
        assertEquals(6, ten.column)
        assertEquals(1, ten.row)
        // 19 December 2026 is 10 Rajab in this reckoning, so today lands in the Saturday column.
        assertEquals(10, Hijri.of(LocalDate.of(2026, 12, 19)).day)
    }

    @Test
    fun everyDayOfTheMonthIsPresentOnceAndRowsRunSevenWide() {
        val cells = Hijri.monthCells(rajab1448)
        assertEquals(rajab1448.lengthOfMonth(), cells.size)
        assertEquals((1..rajab1448.lengthOfMonth()).toList(), cells.map { it.day })
        cells.forEach { cell ->
            val expected = Hijri.column(Hijri.weekdayOf(rajab1448.with(ChronoField.DAY_OF_MONTH, cell.day.toLong())))
            assertEquals("day ${cell.day}", expected, cell.column)
        }
    }

    @Test
    fun theHeaderRunsSundayToSaturday() {
        assertEquals(listOf("ح", "ن", "ث", "ر", "خ", "ج", "س"), Hijri.weekdayAr)
        assertEquals(
            listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"),
            Hijri.weekdayNamesAr
        )
    }

    @Test
    fun theGregorianDateIsWrittenOutNotDashed() {
        val d = LocalDate.of(2026, 12, 19)
        assertEquals("السبت ١٩ دجنبر ٢٠٢٦", Hijri.gregorianAr(d))
        assertEquals("Saturday 19 December 2026", Hijri.gregorianEn(d))
    }
}
