package com.anis.app.data.db

/**
 * The one-time move of bookmarks from the old preference key into the database.
 *
 * The marker lives in the database, not in the table it fills. Deciding "already imported" by asking
 * whether the bookmarks table is empty is wrong in one case that matters: someone upgrades, deletes
 * every bookmark on purpose, and the next start would put them all back. The marker is written last,
 * after the import and after the old set is cleared, so a crash in between simply imports again.
 */
class LegacyBookmarkImport(
    private val bookmarks: BookmarkDao,
    private val meta: MetaDao,
    private val legacyBookmarks: suspend () -> Set<String>,
    private val ayahCounts: suspend () -> List<Int>,
    private val onImported: suspend () -> Unit = {}
) {

    suspend fun run() {
        if (meta.has(KEY)) return
        val legacy = legacyBookmarks()
        if (legacy.isNotEmpty()) {
            val counts = runCatching { ayahCounts() }.getOrDefault(emptyList())
            val now = System.currentTimeMillis()
            bookmarks.insertAll(
                legacy.mapNotNull { it.toIntOrNull() }
                    .map { BookmarkEntity(it, surahOf(it, counts), now) }
            )
        }
        onImported()
        meta.put(MetaEntity(KEY, "1"))
    }

    private fun surahOf(ayahNumber: Int, counts: List<Int>): Int {
        var seen = 0
        counts.forEachIndexed { index, inSurah ->
            seen += inSurah
            if (ayahNumber <= seen) return index + 1
        }
        return 0
    }

    companion object {
        const val KEY = "bookmarks_imported"
    }
}
