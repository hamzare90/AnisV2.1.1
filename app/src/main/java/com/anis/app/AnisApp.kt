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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

const val ADHAN_CHANNEL = "adhan_channel"

class AnisApp : Application() {

    val settings by lazy { com.anis.app.data.settings.SettingsRepository(this) }

    /**
     * The app's own database: bookmarks, the prayer log and download records. Everything the user
     * creates lives here; DataStore keeps only settings.
     */
    val db by lazy { com.anis.app.data.db.AnisDatabase.get(this) }

    /** Bookmarked ayah numbers, mushaf-wide, newest first. */
    fun bookmarks(): kotlinx.coroutines.flow.Flow<Set<Int>> =
        db.bookmarks().numbers().map { it.toSet() }

    /** Returns true when the ayah is now bookmarked. */
    suspend fun toggleBookmark(ayahNumber: Int, surah: Int): Boolean {
        val dao = db.bookmarks()
        return if (dao.contains(ayahNumber)) {
            dao.delete(ayahNumber)
            false
        } else {
            dao.insert(
                com.anis.app.data.db.BookmarkEntity(
                    ayahNumber = ayahNumber,
                    surah = surah,
                    createdAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    /** The prayers marked as prayed on one local day (yyyy-MM-dd). */
    fun loggedPrayers(day: String): kotlinx.coroutines.flow.Flow<Set<String>> =
        db.prayerLog().loggedOn(day).map { it.toSet() }

    suspend fun setPrayerLogged(day: String, prayer: String, logged: Boolean) {
        val dao = db.prayerLog()
        if (logged) {
            dao.insert(
                com.anis.app.data.db.PrayerLogEntity(
                    day = day,
                    prayer = prayer,
                    loggedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.delete(day, prayer)
        }
    }

    suspend fun recordDownload(reciterId: String, surah: Int, bytes: Long) {
        db.downloads().insert(
            com.anis.app.data.db.DownloadEntity(reciterId, surah, bytes, System.currentTimeMillis())
        )
    }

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
        appScope.launch { runCatching { importLegacyState() } }
    }

    /**
     * Before Room there was one preference key holding the bookmarks as text. They are copied into
     * the database once, on the first start after the upgrade, and only when the table is still
     * empty so a second run cannot resurrect something the user removed.
     */
    private suspend fun importLegacyState() {
        val dao = db.bookmarks()
        if (dao.count() != 0) return
        val legacy = settings.settings.first().bookmarks
        if (legacy.isEmpty()) return
        val counts = runCatching { quranRepo.ayahCounts() }.getOrNull().orEmpty()
        fun surahOf(ayahNumber: Int): Int {
            var seen = 0
            counts.forEachIndexed { index, inSurah ->
                seen += inSurah
                if (ayahNumber <= seen) return index + 1
            }
            return 0
        }
        val now = System.currentTimeMillis()
        dao.insertAll(
            legacy.mapNotNull { it.toIntOrNull() }
                .map { com.anis.app.data.db.BookmarkEntity(it, surahOf(it), now) }
        )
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
