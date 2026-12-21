package com.anis.app.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.anis.app.R
import com.anis.app.ui.theme.AnisTheme

/**
 * The one icon family the app draws with.
 *
 * Every icon is a vector in the app itself: a 24dp grid, a two-tone gold palette (a cream highlight, a
 * gold body, a deep amber shadow side) and an ink cut for depth. The four destinations also have a
 * solid variant, used only for the selected slot, so selection reads as a shape and not only as colour.
 *
 * Two colourways ship: the gold-on-dark one and a darker one for the light theme, because the tones are
 * baked into the vector rather than applied as a tint. A tint would flatten the two tones back into one
 * flat colour, which is exactly what the family is not. So screens draw these untinted, and pick the
 * colourway from the theme with [anisPainter].
 */
class AnisIcon(@DrawableRes val dark: Int, @DrawableRes val light: Int)

object AnisIcons {
    val Home = AnisIcon(R.drawable.ic_g_home, R.drawable.ic_g_light_home)
    val HomeSolid = AnisIcon(R.drawable.ic_g_home_solid, R.drawable.ic_g_light_home_solid)
    val Quran = AnisIcon(R.drawable.ic_g_quran, R.drawable.ic_g_light_quran)
    val QuranSolid = AnisIcon(R.drawable.ic_g_quran_solid, R.drawable.ic_g_light_quran_solid)
    val Adhkar = AnisIcon(R.drawable.ic_g_adhkar, R.drawable.ic_g_light_adhkar)
    val AdhkarSolid = AnisIcon(R.drawable.ic_g_adhkar_solid, R.drawable.ic_g_light_adhkar_solid)
    val More = AnisIcon(R.drawable.ic_g_more, R.drawable.ic_g_light_more)
    val MoreSolid = AnisIcon(R.drawable.ic_g_more_solid, R.drawable.ic_g_light_more_solid)

    val Prayer = AnisIcon(R.drawable.ic_g_prayer, R.drawable.ic_g_light_prayer)
    val Qibla = AnisIcon(R.drawable.ic_g_qibla, R.drawable.ic_g_light_qibla)
    val Tasbih = AnisIcon(R.drawable.ic_g_tasbih, R.drawable.ic_g_light_tasbih)
    val Calendar = AnisIcon(R.drawable.ic_g_calendar, R.drawable.ic_g_light_calendar)
    val Alarm = AnisIcon(R.drawable.ic_g_alarm, R.drawable.ic_g_light_alarm)
    val Night = AnisIcon(R.drawable.ic_g_night, R.drawable.ic_g_light_night)

    val Headphones = AnisIcon(R.drawable.ic_g_headphones, R.drawable.ic_g_light_headphones)
    val Ambience = AnisIcon(R.drawable.ic_g_ambience, R.drawable.ic_g_light_ambience)
    val Play = AnisIcon(R.drawable.ic_g_play, R.drawable.ic_g_light_play)
    val Pause = AnisIcon(R.drawable.ic_g_pause, R.drawable.ic_g_light_pause)
    val Next = AnisIcon(R.drawable.ic_g_next, R.drawable.ic_g_light_next)
    val Previous = AnisIcon(R.drawable.ic_g_previous, R.drawable.ic_g_light_previous)
    val Download = AnisIcon(R.drawable.ic_g_download, R.drawable.ic_g_light_download)
    val Check = AnisIcon(R.drawable.ic_g_check, R.drawable.ic_g_light_check)
    val Queue = AnisIcon(R.drawable.ic_g_queue, R.drawable.ic_g_light_queue)
    val Heart = AnisIcon(R.drawable.ic_g_heart, R.drawable.ic_g_light_heart)
    val HeartSolid = AnisIcon(R.drawable.ic_g_heart_solid, R.drawable.ic_g_light_heart_solid)
    val Share = AnisIcon(R.drawable.ic_g_share, R.drawable.ic_g_light_share)

    val Settings = AnisIcon(R.drawable.ic_g_settings, R.drawable.ic_g_light_settings)
    val Search = AnisIcon(R.drawable.ic_g_search, R.drawable.ic_g_light_search)
    val Back = AnisIcon(R.drawable.ic_g_back, R.drawable.ic_g_light_back)
    val Chevron = AnisIcon(R.drawable.ic_g_chevron, R.drawable.ic_g_light_chevron)
    val Location = AnisIcon(R.drawable.ic_g_location, R.drawable.ic_g_light_location)
    val Plus = AnisIcon(R.drawable.ic_g_plus, R.drawable.ic_g_light_plus)
    val Minus = AnisIcon(R.drawable.ic_g_minus, R.drawable.ic_g_light_minus)
    val Refresh = AnisIcon(R.drawable.ic_g_refresh, R.drawable.ic_g_light_refresh)
}

/** The colourway that belongs to the current theme. The tones are in the vector, so no tint is used. */
@Composable
fun anisPainter(icon: AnisIcon): Painter =
    painterResource(if (AnisTheme.colors.isDark) icon.dark else icon.light)
