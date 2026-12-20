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
    val method: String = "MUSLIM_WORLD_LEAGUE",
    val hanafi: Boolean = false,
    val adhanPrayers: Set<String> = setOf("fajr", "dhuhr", "asr", "maghrib", "isha"),
    val theme: String = "SYSTEM",
    val dynamicColor: Boolean = false,
    val hijriOffset: Int = 0,
    val tasbihCount: Int = 0,
    val lastSurah: Int = 0,
    val lastAyah: Int = 1,
    /** Where the listener stopped in each surah, in milliseconds. */
    val positions: Map<Int, Long> = emptyMap(),
    /** The single continue-listening point: the surah and the millisecond. */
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
            hanafi = p[K.HANAFI] ?: d.hanafi,
            adhanPrayers = p[K.ADHAN] ?: d.adhanPrayers,
            theme = p[K.THEME] ?: d.theme,
            dynamicColor = p[K.DYNAMIC] ?: d.dynamicColor,
            hijriOffset = p[K.HIJRI] ?: 0,
            tasbihCount = p[K.TASBIH] ?: 0,
            lastSurah = p[K.LAST_SURAH] ?: 0,
            lastAyah = p[K.LAST_AYAH] ?: 1,
            positions = (p[K.POSITIONS] ?: emptySet()).mapNotNull { entry ->
                val parts = entry.split('=')
                val surah = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
                val ms = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
                surah to ms
            }.toMap(),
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
    suspend fun setPlaybackPosition(surah: Int, ms: Long) = ds.edit { prefs ->
        val current = (prefs[K.POSITIONS] ?: emptySet())
            .filterNot { it.substringBefore('=') == surah.toString() }
            .toSet()
        prefs[K.POSITIONS] = current + "$surah=$ms"
        prefs[K.LAST_SURAH] = surah
        prefs[K.LAST_POS_MS] = ms.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    suspend fun positionOf(surah: Int): Long =
        settings.first().positions[surah] ?: 0L
}
