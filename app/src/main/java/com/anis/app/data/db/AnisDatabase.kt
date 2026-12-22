package com.anis.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The app's own store: the things the user creates and expects to survive a reinstall of the UI
 * state, kept in one place instead of being spread across preference keys.
 */
@Database(
    entities = [BookmarkEntity::class, PrayerLogEntity::class, DownloadEntity::class, MetaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AnisDatabase : RoomDatabase() {
    abstract fun bookmarks(): BookmarkDao
    abstract fun prayerLog(): PrayerLogDao
    abstract fun downloads(): DownloadDao
    abstract fun meta(): MetaDao

    companion object {
        @Volatile
        private var instance: AnisDatabase? = null

        fun get(context: Context): AnisDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AnisDatabase::class.java,
                "anis.db"
            ).build().also { instance = it }
        }
    }
}
