package com.anis.app.core

import java.time.Duration

/** Arabic-Indic digits, used for anything that reads as Arabic prose. */
fun String.toArabicDigits(): String =
    map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun Int.toArabicDigits(): String = toString().toArabicDigits()

fun Duration.toClock(): String {
    val s = seconds.coerceAtLeast(0)
    return "%02d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
}
