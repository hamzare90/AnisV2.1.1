package com.anis.app.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

object Hijri {
    val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    val monthsEn = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula", "Jumada al-Akhira",
        "Rajab", "Shaban", "Ramadan", "Shawwal", "Dhu al-Qadah", "Dhu al-Hijjah"
    )

    /** The grid is drawn Sunday first, so this is the header order, right to left in Arabic. */
    val weekdayAr = listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    val weekdayEn = listOf("S", "M", "T", "W", "T", "F", "S")
    val weekdayNamesAr =
        listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

    /** Moroccan month names, the ones a reader here uses for the Gregorian date. */
    val monthsGregorianAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "ماي", "يونيو",
        "يوليوز", "غشت", "شتنبر", "أكتوبر", "نونبر", "دجنبر"
    )

    /** Sunday-first column for a weekday. java.time counts Monday as 1, Sunday as 7. */
    fun column(day: DayOfWeek): Int = day.value % 7

    /** The weekday of a Hijri date. ChronoLocalDate exposes it as a field, not a Kotlin property. */
    fun weekdayOf(date: HijrahDate): DayOfWeek = DayOfWeek.of(date.get(ChronoField.DAY_OF_WEEK))

    data class Cell(val day: Int, val column: Int, val row: Int)

    /**
     * Where each day of the month sits in a Sunday-first week grid. Day one starts under its own
     * weekday, so a reader can check the page against a paper calendar.
     */
    fun monthCells(anchor: HijrahDate): List<Cell> {
        val first = anchor.with(ChronoField.DAY_OF_MONTH, 1)
        val lead = column(weekdayOf(first))
        return (1..anchor.lengthOfMonth()).map { d ->
            val index = lead + d - 1
            Cell(day = d, column = index % 7, row = index / 7)
        }
    }

    data class Parts(val year: Int, val month: Int, val day: Int)

    fun of(date: LocalDate, offsetDays: Int = 0): Parts {
        val h = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        return Parts(
            h.get(ChronoField.YEAR),
            h.get(ChronoField.MONTH_OF_YEAR),
            h.get(ChronoField.DAY_OF_MONTH)
        )
    }

    fun formatAr(date: LocalDate, offsetDays: Int = 0): String {
        val p = of(date, offsetDays)
        return "${p.day.toArabicDigits()} ${monthsAr[p.month - 1]} ${p.year.toArabicDigits()} هـ"
    }

    /** "السبت ١٩ دجنبر ٢٠٢٦" - written out, because "19-12-2026" reads badly inside Arabic text. */
    fun gregorianAr(date: LocalDate): String =
        "${weekdayNamesAr[column(date.dayOfWeek)]} ${date.dayOfMonth.toArabicDigits()} " +
            "${monthsGregorianAr[date.monthValue - 1]} ${date.year.toArabicDigits()}"

    fun gregorianEn(date: LocalDate): String =
        date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ENGLISH))

    fun formatEn(date: LocalDate, offsetDays: Int = 0): String {
        val p = of(date, offsetDays)
        return "${p.day} ${monthsEn[p.month - 1]} ${p.year} AH"
    }
}
