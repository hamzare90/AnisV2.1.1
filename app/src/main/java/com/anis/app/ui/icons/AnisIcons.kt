package com.anis.app.ui.icons

import androidx.annotation.DrawableRes
import com.anis.app.R

/**
 * The one icon family the app draws with.
 *
 * Every icon is a vector in the app itself: a 24dp grid, a 1.7dp stroke, round caps and round joins,
 * and one optical size, so a 16dp icon in a list and a 28dp icon in the bar look like the same hand
 * drew them. The four destinations also have a filled variant, used only for the selected state, so
 * selection reads without colour alone.
 *
 * Nothing here comes from a generic icon font: a stock Material icon beside a Cairo label is a large
 * part of what made the app look like a stock app.
 */
object AnisIcons {
    @DrawableRes val Home = R.drawable.ic_home
    @DrawableRes val HomeFilled = R.drawable.ic_home_filled
    @DrawableRes val Quran = R.drawable.ic_quran
    @DrawableRes val QuranFilled = R.drawable.ic_quran_filled
    @DrawableRes val Adhkar = R.drawable.ic_adhkar
    @DrawableRes val AdhkarFilled = R.drawable.ic_adhkar_filled
    @DrawableRes val More = R.drawable.ic_more
    @DrawableRes val MoreFilled = R.drawable.ic_more_filled

    @DrawableRes val Prayer = R.drawable.ic_prayer
    @DrawableRes val Qibla = R.drawable.ic_qibla
    @DrawableRes val Tasbih = R.drawable.ic_tasbih
    @DrawableRes val Calendar = R.drawable.ic_calendar
    @DrawableRes val Alarm = R.drawable.ic_alarm
    @DrawableRes val Night = R.drawable.ic_night

    @DrawableRes val Headphones = R.drawable.ic_headphones
    @DrawableRes val Ambience = R.drawable.ic_ambience
    @DrawableRes val Play = R.drawable.ic_play
    @DrawableRes val Pause = R.drawable.ic_pause
    @DrawableRes val Next = R.drawable.ic_next
    @DrawableRes val Previous = R.drawable.ic_previous
    @DrawableRes val Download = R.drawable.ic_download
    @DrawableRes val Check = R.drawable.ic_check
    @DrawableRes val Queue = R.drawable.ic_queue
    @DrawableRes val Heart = R.drawable.ic_heart
    @DrawableRes val HeartFilled = R.drawable.ic_heart_filled
    @DrawableRes val Share = R.drawable.ic_share

    @DrawableRes val Settings = R.drawable.ic_settings
    @DrawableRes val Search = R.drawable.ic_search
    @DrawableRes val Back = R.drawable.ic_back
    @DrawableRes val Chevron = R.drawable.ic_chevron
    @DrawableRes val Location = R.drawable.ic_location
    @DrawableRes val Plus = R.drawable.ic_plus
    @DrawableRes val Minus = R.drawable.ic_minus
    @DrawableRes val Refresh = R.drawable.ic_refresh
}
