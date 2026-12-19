package com.anis.islamic

import android.app.Application
import android.content.Context
import com.anis.islamic.data.Mp3QuranApi
import com.anis.islamic.data.PrayerApi

class AnisApp : Application() {
    val recitersApi by lazy { Mp3QuranApi() }
    val prayerApi by lazy { PrayerApi() }

    val prefs by lazy { getSharedPreferences("anis", Context.MODE_PRIVATE) }

    var darkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", true)
        set(value) = prefs.edit().putBoolean("dark_theme", value).apply()

    fun favourites(): MutableSet<Int> =
        prefs.getStringSet("favourites", emptySet())!!.mapNotNull { it.toIntOrNull() }.toMutableSet()

    fun toggleFavourite(surah: Int): Boolean {
        val set = favourites()
        val added = if (set.contains(surah)) { set.remove(surah); false } else { set.add(surah); true }
        prefs.edit().putStringSet("favourites", set.map { it.toString() }.toSet()).apply()
        return added
    }

    fun lastTrack(): String? = prefs.getString("last_track", null)
    fun saveLastTrack(value: String) = prefs.edit().putString("last_track", value).apply()
}
