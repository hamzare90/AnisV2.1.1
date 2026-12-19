package com.anis.app.core

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

object Hijri {
    val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    val monthsEn = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula", "Jumada al-Akhira",
        "Rajab", "Shaban", "Ramadan", "Shawwal", "Dhu al-Qadah", "Dhu al-Hijjah"
    )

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

    fun formatEn(date: LocalDate, offsetDays: Int = 0): String {
        val p = of(date, offsetDays)
        return "${p.day} ${monthsEn[p.month - 1]} ${p.year} AH"
    }
}
