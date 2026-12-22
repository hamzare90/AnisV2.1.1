package com.anis.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("anis_settings")

/** Everything the app remembers, in one DataStore. No screen writes preferences directly. */
data class UserSettings(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val city: String? = null,
    /** The estimate the app ships for Morocco, with per-prayer offsets to tune it. */
    val method: String = com.anis.app.core.PrayerMethods.MOROCCO_ESTIMATE,
    /** Minutes added to each prayer, keyed by the prayer key. */
    val prayerOffsets: Map<String, Int> = emptyMap(),
    val hanafi: Boolean = false,
    val adhanPrayers: Set<String> = setOf("fajr", "dhuhr", "asr", "maghrib", "isha"),
    val theme: String = "SYSTEM",
    val dynamicColor: Boolean = false,
    val hijriOffset: Int = 0,
    val tasbihCount: Int = 0,
    val lastSurah: Int = 0,
    val lastAyah: Int = 1,
    /**
     * Where the listener stopped, keyed "reciter|surah", in milliseconds. Keyed by the recording and
     * not just the surah: two reciters take different times over the same surah, so a timestamp from
     * one recording is meaningless in the other.
     */
    val positions: Map<String, Long> = emptyMap(),
    /** The single continue-listening point: which reciter, which surah, which millisecond. */
    val lastReciterId: String? = null,
    val lastPositionMs: Long = 0,
    val bookmarks: Set<String> = emptySet()
)

class SettingsRepository(context: Context) {
    private val ds = context.applicationContext.dataStore

    private object K {
        val LAT = doublePreferencesKey("lat")
        val LON = doublePreferencesKey("lon")
        val CITY = stringPreferencesKey("city")
        val METHOD = stringPreferencesKey("method")
        val OFFSETS = stringSetPreferencesKey("prayer_offsets")
        val HANAFI = booleanPreferencesKey("hanafi")
        val ADHAN = stringSetPreferencesKey("adhan_prayers")
        val THEME = stringPreferencesKey("theme")
        val DYNAMIC = booleanPreferencesKey("dynamic")
        val HIJRI = intPreferencesKey("hijri_offset")
        val TASBIH = intPreferencesKey("tasbih")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val POSITIONS = stringSetPreferencesKey("positions")
        val LAST_POS_MS = intPreferencesKey("last_position_ms")
        val LAST_RECITER = stringPreferencesKey("last_reciter")
        val ADHKAR_DAY = intPreferencesKey("adhkar_day")
        val ADHKAR_COUNTS = stringSetPreferencesKey("adhkar_counts")
    }

    val settings: Flow<UserSettings> = ds.data.map { p ->
        val d = UserSettings()
        UserSettings(
            latitude = p[K.LAT],
            longitude = p[K.LON],
            city = p[K.CITY],
            method = p[K.METHOD] ?: d.method,
            prayerOffsets = (p[K.OFFSETS] ?: emptySet()).mapNotNull { entry ->
                val key = entry.substringBefore('=')
                val minutes = entry.substringAfter('=', "").toIntOrNull() ?: return@mapNotNull null
                key to minutes
            }.toMap(),
            hanafi = p[K.HANAFI] ?: d.hanafi,
            adhanPrayers = p[K.ADHAN] ?: d.adhanPrayers,
            theme = p[K.THEME] ?: d.theme,
            dynamicColor = p[K.DYNAMIC] ?: d.dynamicColor,
            hijriOffset = p[K.HIJRI] ?: 0,
            tasbihCount = p[K.TASBIH] ?: 0,
            lastSurah = p[K.LAST_SURAH] ?: 0,
            lastAyah = p[K.LAST_AYAH] ?: 1,
            positions = (p[K.POSITIONS] ?: emptySet()).mapNotNull { entry ->
                val key = entry.substringBefore('=')
                val ms = entry.substringAfter('=', "").toLongOrNull() ?: return@mapNotNull null
                if (!key.contains('|')) return@mapNotNull null
                key to ms
            }.toMap(),
            lastReciterId = p[K.LAST_RECITER],
            lastPositionMs = (p[K.LAST_POS_MS] ?: 0).toLong(),
            bookmarks = p[K.BOOKMARKS] ?: emptySet()
        )
    }

    private suspend fun <T> put(key: Preferences.Key<T>, v: T) = ds.edit { it[key] = v }

    suspend fun setLocation(lat: Double, lon: Double, city: String?) = ds.edit {
        it[K.LAT] = lat
        it[K.LON] = lon
        if (city != null) it[K.CITY] = city else it.remove(K.CITY)
    }

    suspend fun clearLocation() = ds.edit {
        it.remove(K.LAT)
        it.remove(K.LON)
        it.remove(K.CITY)
    }

    suspend fun setMethod(v: String) = put(K.METHOD, v)

    /** Minutes to add to one prayer, positive or negative; zero removes the entry. */
    suspend fun setPrayerOffset(prayerKey: String, minutes: Int) = ds.edit { prefs ->
        val current = (prefs[K.OFFSETS] ?: emptySet()).filterNot { it.substringBefore('=') == prayerKey }.toSet()
        prefs[K.OFFSETS] = if (minutes == 0) current else current + "$prayerKey=$minutes"
    }
    suspend fun setHanafi(v: Boolean) = put(K.HANAFI, v)
    suspend fun setAdhanPrayers(v: Set<String>) = put(K.ADHAN, v)
    suspend fun setTheme(v: String) = put(K.THEME, v)
    suspend fun setDynamicColor(v: Boolean) = put(K.DYNAMIC, v)
    suspend fun setHijriOffset(v: Int) = put(K.HIJRI, v)
    suspend fun setTasbih(v: Int) = put(K.TASBIH, v)
    /** Today's dhikr counts, keyed by dhikr id. Counts from an earlier day are dropped. */
    suspend fun adhkarCounts(day: Long): Map<Int, Int> {
        val prefs = ds.data.first()
        if ((prefs[K.ADHKAR_DAY] ?: -1).toLong() != day) return emptyMap()
        return (prefs[K.ADHKAR_COUNTS] ?: emptySet()).mapNotNull { entry ->
            val parts = entry.split('=')
            val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val count = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            id to count
        }.toMap()
    }

    suspend fun setAdhkarCount(day: Long, id: Int, count: Int) = ds.edit { prefs ->
        val sameDay = (prefs[K.ADHKAR_DAY] ?: -1).toLong() == day
        val current = if (sameDay) prefs[K.ADHKAR_COUNTS] ?: emptySet() else emptySet()
        val cleaned = current.filterNot { it.substringBefore('=') == id.toString() }.toSet()
        prefs[K.ADHKAR_DAY] = day.toInt()
        prefs[K.ADHKAR_COUNTS] = cleaned + "$id=$count"
    }

    /**
     * Drops the old bookmark key after its contents have been moved into the database. The database
     * marker, not this key, decides whether the import has happened.
     */
    suspend fun clearLegacyBookmarks() = ds.edit { it.remove(K.BOOKMARKS) }

    /** Returns true when the ayah is now bookmarked. */
    suspend fun toggleBookmark(ayahNumber: Int): Boolean {
        var added = false
        ds.edit { prefs ->
            val current = prefs[K.BOOKMARKS] ?: emptySet()
            val key = ayahNumber.toString()
            added = !current.contains(key)
            prefs[K.BOOKMARKS] = if (added) current + key else current - key
        }
        return added
    }

    suspend fun setLastRead(surah: Int, ayah: Int) = ds.edit {
        it[K.LAST_SURAH] = surah
        it[K.LAST_AYAH] = ayah
    }

    /**
     * Remembers where the listener stopped. The per-surah map is what resume reads; the single
     * last position is what the home card's continue button uses.
     */
    suspend fun setPlaybackPosition(reciterId: String, surah: Int, ms: Long) = ds.edit { prefs ->
        val key = resumeKey(reciterId, surah)
        val current = (prefs[K.POSITIONS] ?: emptySet()).filterNot { it.substringBefore('=') == key }.toSet()
        prefs[K.POSITIONS] = current + "$key=$ms"
        prefs[K.LAST_RECITER] = reciterId
        prefs[K.LAST_SURAH] = surah
        prefs[K.LAST_POS_MS] = ms.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    /** Milliseconds to start at in this recording; zero when this reciter has not been played here. */
    suspend fun positionOf(reciterId: String, surah: Int): Long =
        settings.first().positions[resumeKey(reciterId, surah)] ?: 0L

    companion object {
        fun resumeKey(reciterId: String, surah: Int): String = "$reciterId|$surah"
    }
}
