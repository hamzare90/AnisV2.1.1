package com.anis.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.anis.app.alarm.AdhanScheduler
import com.anis.app.data.Mp3QuranApi
import com.anis.app.data.prayer.LocationProvider
import com.anis.app.data.prayer.LocationUseCase
import com.anis.app.data.prayer.PrayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

const val ADHAN_CHANNEL = "adhan_channel"

class AnisApp : Application() {

    val settings by lazy { com.anis.app.data.settings.SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            ADHAN_CHANNEL,
            getString(R.string.adhan_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.adhan_channel_desc)
            setSound(null, null) // the adhan itself is played by the foreground service
        }
        nm.createNotificationChannel(channel)
        locationUseCase.onLocationChanged = { adhanScheduler.rescheduleAll() }
        appScope.launch { runCatching { adhanScheduler.rescheduleAll() } }
    }

    val recitersApi by lazy { Mp3QuranApi() }

    /** The adhkar collection, bundled as one JSON asset. */
    val adhkarRepo by lazy { com.anis.app.data.adhkar.AdhkarRepository(assets) }

    /** The Uthmani text, bundled in assets and parsed once. */
    val quranRepo by lazy { com.anis.app.data.quran.QuranRepository(assets) }

    /** Prayer times are computed offline from the saved coordinates. */
    val prayerRepo by lazy { PrayerRepository() }
    val locationProvider by lazy { LocationProvider(this) }
    val locationUseCase by lazy { LocationUseCase(locationProvider, settings) }

    /** Re-books the adhan alarms after a location change, a reboot or a settings change. */
    val adhanScheduler by lazy { AdhanScheduler(this, settings, prayerRepo) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
