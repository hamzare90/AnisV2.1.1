package com.anis.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.data.db.AnisDatabase
import com.anis.app.data.db.BookmarkEntity
import com.anis.app.data.db.DownloadEntity
import com.anis.app.data.db.PrayerLogEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The store the user's own data lives in: bookmarks, the prayer log and download records. Runs
 * against an in-memory database, so it proves the schema and the queries, not just that they compile.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class RoomStoreTest {

    private lateinit var db: AnisDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AnisDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun bookmarksAreStoredAndRemoved() = runBlocking {
        val dao = db.bookmarks()
        assertFalse(dao.contains(7))
        dao.insert(BookmarkEntity(ayahNumber = 7, surah = 1, createdAt = 1_000))
        dao.insert(BookmarkEntity(ayahNumber = 262, surah = 2, createdAt = 2_000))
        assertTrue(dao.contains(7))
        // Newest first, which is the order the library shows them in.
        assertEquals(listOf(262, 7), dao.numbers().first())
        dao.delete(7)
        assertFalse(dao.contains(7))
        assertEquals(listOf(262), dao.numbers().first())
    }

    @Test
    fun bookmarksFromTheOldPreferenceImportOnceWithoutDuplicating() = runBlocking {
        val dao = db.bookmarks()
        val legacy = listOf(1, 2, 3).map { BookmarkEntity(it, 1, 0) }
        dao.insertAll(legacy)
        dao.insertAll(legacy) // the import runs again: IGNORE keeps the first row
        assertEquals(3, dao.count())
    }

    @Test
    fun thePrayerLogIsPerDayAndCanBeUndone() = runBlocking {
        val dao = db.prayerLog()
        dao.insert(PrayerLogEntity(day = "2026-12-22", prayer = "fajr", loggedAt = 1))
        dao.insert(PrayerLogEntity(day = "2026-12-22", prayer = "isha", loggedAt = 2))
        dao.insert(PrayerLogEntity(day = "2026-12-21", prayer = "fajr", loggedAt = 3))
        assertEquals(setOf("fajr", "isha"), dao.loggedOn("2026-12-22").first().toSet())
        assertEquals(listOf("fajr"), dao.loggedOn("2026-12-21").first())
        dao.delete("2026-12-22", "fajr")
        assertEquals(listOf("isha"), dao.loggedOn("2026-12-22").first())
        assertEquals("2026-12-22" to 1, dao.recentDays(1).first().first().let { it.day to it.count })
    }

    @Test
    fun downloadRecordsAreKeyedByRecordingAndSurah() = runBlocking {
        val dao = db.downloads()
        dao.insert(DownloadEntity("alafasy", 1, 1_200_000, 10))
        dao.insert(DownloadEntity("alafasy", 2, 900_000, 20))
        dao.insert(DownloadEntity("husary", 1, 700_000, 30))
        // The same surah from another reciter is a separate download, not a replacement.
        assertEquals(3, dao.all().first().size)
        assertEquals(2, dao.forReciter("alafasy").first().size)
        dao.insert(DownloadEntity("alafasy", 1, 1_300_000, 40)) // re-download replaces
        assertEquals(2, dao.forReciter("alafasy").first().size)
        dao.delete("alafasy", 2)
        assertEquals(1, dao.forReciter("alafasy").first().size)
    }
}
