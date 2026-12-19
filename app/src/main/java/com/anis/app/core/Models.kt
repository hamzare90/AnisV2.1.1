package com.anis.app.core

import java.time.ZonedDateTime

enum class Prayer(val key: String, val ar: String, val en: String) {
    FAJR("fajr", "الفجر", "Fajr"),
    SUNRISE("sunrise", "الشروق", "Sunrise"),
    DHUHR("dhuhr", "الظهر", "Dhuhr"),
    ASR("asr", "العصر", "Asr"),
    MAGHRIB("maghrib", "المغرب", "Maghrib"),
    ISHA("isha", "العشاء", "Isha");

    companion object {
        fun fromKey(k: String?) = entries.firstOrNull { it.key == k }
        /** Sunrise is not a prayer, so it never carries an adhan. */
        val withAdhan = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

data class PrayerTimeEntry(val prayer: Prayer, val time: ZonedDateTime)
