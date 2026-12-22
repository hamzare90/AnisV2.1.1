package com.anis.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT ayahNumber FROM bookmarks ORDER BY createdAt DESC")
    fun numbers(): Flow<List<Int>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun all(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE ayahNumber = :ayahNumber)")
    suspend fun contains(ayahNumber: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(bookmarks: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks WHERE ayahNumber = :ayahNumber")
    suspend fun delete(ayahNumber: Int)

    @Query("SELECT COUNT(*) FROM bookmarks")
    suspend fun count(): Int
}

@Dao
interface PrayerLogDao {
    @Query("SELECT prayer FROM prayer_log WHERE day = :day")
    fun loggedOn(day: String): Flow<List<String>>

    @Query("SELECT day, COUNT(*) AS count FROM prayer_log GROUP BY day ORDER BY day DESC LIMIT :days")
    fun recentDays(days: Int): Flow<List<DayCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: PrayerLogEntity)

    @Query("DELETE FROM prayer_log WHERE day = :day AND prayer = :prayer")
    suspend fun delete(day: String, prayer: String)
}

data class DayCount(val day: String, val count: Int)

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY completedAt DESC")
    fun all(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE reciterId = :reciterId")
    fun forReciter(reciterId: String): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity)

    @Query("DELETE FROM downloads WHERE reciterId = :reciterId AND surah = :surah")
    suspend fun delete(reciterId: String, surah: Int)
}

@Dao
interface MetaDao {
    @Query("SELECT EXISTS(SELECT 1 FROM meta WHERE key = :key)")
    suspend fun has(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(row: MetaEntity)

    @Query("DELETE FROM meta WHERE key = :key")
    suspend fun remove(key: String)
}
