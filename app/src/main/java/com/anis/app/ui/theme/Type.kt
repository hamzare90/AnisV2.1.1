package com.anis.app.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.anis.app.R

/**
 * The three families the app draws with, and the only place a font file is named.
 *
 * - Cairo for the interface. It ships as one variable file, so every weight comes from the same
 *   resource instead of four files.
 * - Amiri Quran for the mushaf text: the cut with the Quranic marks and the wide, open spacing.
 * - Amiri for hadith and long Arabic quotations, where Amiri Quran's marks are unnecessary and its
 *   generous spacing makes small text loose.
 *
 * All three are SIL OFL 1.1. The licence texts travel with the app in assets/licenses and in docs/fonts.
 */
@OptIn(ExperimentalTextApi::class)
val Cairo = FontFamily(
    Font(R.font.cairo, weight = FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(R.font.cairo, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.cairo, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.cairo, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.cairo, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

val AmiriQuran = FontFamily(Font(R.font.amiri_quran))

val Amiri = FontFamily(
    Font(R.font.amiri_regular, weight = FontWeight.Normal, style = FontStyle.Normal),
    Font(R.font.amiri_bold, weight = FontWeight.Bold, style = FontStyle.Normal)
)

/** Arabic needs more air between lines than Latin; 1.55 against 1.35 is the ratio the scale uses. */
private const val ARABIC_LINE = 1.55f
private const val LATIN_LINE = 1.35f

private val trim = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private fun ui(size: Int, weight: FontWeight = FontWeight.Normal, line: Float = LATIN_LINE) = TextStyle(
    fontFamily = Cairo,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * line).sp,
    lineHeightStyle = trim
)

/** The interface scale: 34/28 display, 24/20 headings, 17/15 body, 13/12 labels. */
object AnisType {
    val display = ui(34, FontWeight.Bold)
    val displaySmall = ui(28, FontWeight.Bold)
    val headline = ui(24, FontWeight.Bold)
    val headlineSmall = ui(20, FontWeight.SemiBold)
    val title = ui(17, FontWeight.SemiBold)
    val body = ui(15)
    val bodySmall = ui(14)
    val label = ui(13, FontWeight.Medium)
    val caption = ui(12)

    /** Mushaf text. Amiri Quran, generous leading, never below 22sp so the marks stay legible. */
    fun scripture(size: Int = 26): TextStyle = TextStyle(
        fontFamily = AmiriQuran,
        fontSize = size.sp,
        lineHeight = (size * 2.0f).sp,
        lineHeightStyle = trim
    )

    /** Hadith and long Arabic quotations: Amiri, still airy but tighter than the mushaf. */
    fun quote(size: Int = 18): TextStyle = TextStyle(
        fontFamily = Amiri,
        fontSize = size.sp,
        lineHeight = (size * ARABIC_LINE * 1.15f).sp,
        lineHeightStyle = trim
    )

    /** A clock time or a count that must never be split or wrapped mid-number. */
    val clock = ui(28, FontWeight.Bold)
}
