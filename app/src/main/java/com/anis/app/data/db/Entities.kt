package com.anis.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One saved ayah. The ayah number is the mushaf-wide number, which is what the reader already uses;
 * the surah is stored beside it so a bookmark list can name where it is without loading the text.
 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val ayahNumber: Int,
    val surah: Int,
    val createdAt: Long
)

/**
 * One prayer marked as prayed, on one day. The day is a local date string (yyyy-MM-dd) in the zone
 * the times were computed for, so a travel across time zones does not rewrite yesterday.
 */
@Entity(tableName = "prayer_log", primaryKeys = ["day", "prayer"])
data class PrayerLogEntity(
    val day: String,
    val prayer: String,
    val loggedAt: Long
)

/** A finished download: which recording, which surah, how many bytes, and when. */
@Entity(tableName = "downloads", primaryKeys = ["reciterId", "surah"])
data class DownloadEntity(
    val reciterId: String,
    val surah: Int,
    val bytes: Long,
    val completedAt: Long
)
