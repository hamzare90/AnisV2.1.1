package com.anis.app

import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.data.quran.Ayah
import com.anis.app.data.quran.QuranRepository
import com.anis.app.data.quran.QuranSearchPagingSource
import com.anis.app.data.quran.stripTashkeel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The one list in the app that can genuinely grow: search over the whole mushaf. These tests read
 * the real bundled text, so the counts are the real counts.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class QuranSearchPagingTest {

    private val repository = QuranRepository(RuntimeEnvironment.getApplication().assets)

    @Test
    fun aPageIsAPageAndTheNextKeyContinuesWhereItStopped() = runBlocking {
        val source = QuranSearchPagingSource(repository, "الرحمن")
        val first = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))
        val page = first as PagingSource.LoadResult.Page
        assertEquals(20, page.data.size)
        assertNull("no previous page before the first", page.prevKey)
        assertEquals(20, page.nextKey)

        val second = source.load(PagingSource.LoadParams.Append(key = page.nextKey!!, loadSize = 20, placeholdersEnabled = false))
        val next = second as PagingSource.LoadResult.Page
        assertEquals(20, next.data.size)
        // Matches are scattered across the mushaf, so consecutive matches are not consecutive ayahs;
        // what matters is that the two pages share no ayah.
        assertTrue(
            "pages do not overlap",
            page.data.map { it.number }.intersect(next.data.map { it.number }.toSet()).isEmpty()
        )
    }

    @Test
    fun theLastPageEndsTheListInsteadOfLooping() = runBlocking {
        val source = QuranSearchPagingSource(repository, "الرحمن")
        var key: Int? = null
        var total = 0
        while (true) {
            val k: Int = key ?: 0
            val page = source.load(PagingSource.LoadParams.Append(key = k, loadSize = 50, placeholdersEnabled = false)) as PagingSource.LoadResult.Page
            total += page.data.size
            key = page.nextKey ?: break
        }
        val expected = QuranRepository.parse(java.io.File("src/main/assets/${QuranRepository.ASSET}").bufferedReader())
            .count { it.text.stripTashkeel().contains("الرحمن".stripTashkeel()) }
        assertEquals(expected, total)
        assertTrue("a common word appears in many ayahs, got $total", total > 20)
    }

    @Test
    fun aQueryWithNoMatchesYieldsOneEmptyPage() = runBlocking {
        val source = QuranSearchPagingSource(repository, "زززز")
        val page = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)) as PagingSource.LoadResult.Page
        assertTrue(page.data.isEmpty())
        assertNull(page.nextKey)
    }

    @Test
    fun refreshKeyFallsBackToNothingWithoutAnAnchor() {
        val source = QuranSearchPagingSource(repository, "الرحمن")
        assertNull(source.getRefreshKey(PagingState<Int, Ayah>(emptyList(), null, androidx.paging.PagingConfig(20), 0)))
    }
}
