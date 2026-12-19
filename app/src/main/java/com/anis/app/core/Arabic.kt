package com.anis.app.core

import java.time.Duration

/** Arabic-Indic digits, used for anything that reads as Arabic prose. */
fun String.toArabicDigits(): String =
    map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun Int.toArabicDigits(): String = toString().toArabicDigits()

fun Duration.toClock(): String {
    val s = seconds.coerceAtLeast(0)
    // Locale.ROOT keeps the digits Latin: an Arabic default locale would otherwise print them as
    // Arabic-Indic, which reads differently from the clock times beside them.
    return String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}
