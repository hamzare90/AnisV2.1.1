package com.anis.app.data.quran

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.anis.app.data.quran.Ayah

/**
 * Search results, page by page. Before this the search stopped at forty matches; the mushaf has
 * 6236 ayahs and a common word appears in hundreds of them, so the result list is the one list in
 * the app that can genuinely grow.
 *
 * The match list is computed once per query and then sliced: the scan is a single pass over the
 * text, and repeating it for every page would cost more than the paging saves.
 */
class QuranSearchPagingSource(
    private val repository: QuranRepository,
    private val query: String
) : PagingSource<Int, Ayah>() {

    private var matches: List<Ayah>? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Ayah> {
        return try {
            val all = matches ?: repository.searchAll(query).also { matches = it }
            val start = params.key ?: 0
            val end = (start + params.loadSize).coerceAtMost(all.size)
            if (start >= all.size) {
                return LoadResult.Page(emptyList(), prevKey = null, nextKey = null)
            }
            LoadResult.Page(
                data = all.subList(start, end),
                prevKey = if (start == 0) null else maxOf(0, start - params.loadSize),
                nextKey = if (end >= all.size) null else end
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Ayah>): Int? {
        val anchor = state.anchorPosition ?: return null
        return state.closestPageToPosition(anchor)?.let { page ->
            page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
        }
    }
}
