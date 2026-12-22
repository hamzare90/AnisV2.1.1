package com.anis.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.data.db.AnisDatabase
import com.anis.app.data.db.LegacyBookmarkImport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The upgrade path for bookmarks. The bug this guards against: the import used to run whenever the
 * bookmarks table was empty, so someone who upgraded, deleted every bookmark and restarted got them
 * all back. A restart here is a new importer over the same database, which is what a process restart
 * amounts to.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LegacyBookmarkImportTest {

    private lateinit var db: AnisDatabase
    private var legacy = setOf("7", "262")
    private var cleared = false

    private val counts = listOf(7, 286, 200) // Al-Fatiha, Al-Baqarah, Aal-Imran: enough for the test

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AnisDatabase::class.java
        ).allowMainThreadQueries().build()
        legacy = setOf("7", "262")
        cleared = false
    }

    @After
    fun tearDown() = db.close()

    /** A fresh importer over the same database: what the next launch does. */
    private fun importer() = LegacyBookmarkImport(
        bookmarks = db.bookmarks(),
        meta = db.meta(),
        legacyBookmarks = { legacy },
        ayahCounts = { counts },
        onImported = {
            cleared = true
            legacy = emptySet()
        }
    )

    @Test
    fun theUpgradeMovesBookmarksAndWorksOutTheirSurah() = runBlocking {
        importer().run()
        val stored = db.bookmarks().all().first()
        assertEquals(2, stored.size)
        assertEquals(setOf(7, 262), stored.map { it.ayahNumber }.toSet())
        assertEquals("ayah 7 is in Al-Fatiha", 1, stored.first { it.ayahNumber == 7 }.surah)
        assertEquals("ayah 262 is in Al-Baqarah", 2, stored.first { it.ayahNumber == 262 }.surah)
        assertTrue("the old key is cleared once imported", cleared)
        assertTrue("the marker is recorded", db.meta().has(LegacyBookmarkImport.KEY))
    }

    @Test
    fun deletingEveryBookmarkAndRestartingDoesNotBringThemBack() = runBlocking {
        importer().run()
        db.bookmarks().delete(7)
        db.bookmarks().delete(262)
        assertEquals(0, db.bookmarks().count())

        // Restart. The table is empty, and that used to be the import condition.
        importer().run()
        assertEquals("a restart must not resurrect deleted bookmarks", 0, db.bookmarks().count())
        assertTrue(db.meta().has(LegacyBookmarkImport.KEY))
    }

    @Test
    fun aSecondRunOnTheSameProcessIsANoOp() = runBlocking {
        importer().run()
        importer().run()
        assertEquals(2, db.bookmarks().count())
    }

    @Test
    fun anUpgradeWithNothingToImportStillRecordsTheMarker() = runBlocking {
        legacy = emptySet()
        importer().run()
        assertEquals(0, db.bookmarks().count())
        assertTrue(db.meta().has(LegacyBookmarkImport.KEY))
        // And a legacy set that appears afterwards is not imported: the migration has already run.
        legacy = setOf("1")
        importer().run()
        assertEquals(0, db.bookmarks().count())
    }

    @Test
    fun aBookmarkAddedAfterTheUpgradeSurvivesARestart() = runBlocking {
        importer().run()
        db.bookmarks().insert(
            com.anis.app.data.db.BookmarkEntity(ayahNumber = 1, surah = 1, createdAt = 5)
        )
        importer().run()
        assertEquals(3, db.bookmarks().count())
    }
}
