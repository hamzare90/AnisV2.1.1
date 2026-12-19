package com.anis.app.data.adhkar

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** One dhikr: what to say, how many times, and where it comes from. */
data class Dhikr(
    val id: Int,
    val category: String,
    val text: String,
    val count: Int,
    val source: String
)

/** The five collections the bundled file carries, with a name in each language. */
object AdhkarCategories {
    val all: List<Triple<String, String, String>> = listOf(
        Triple("morning", "أذكار الصباح", "Morning"),
        Triple("evening", "أذكار المساء", "Evening"),
        Triple("after_prayer", "بعد الصلاة", "After prayer"),
        Triple("sleep", "أذكار النوم", "Sleep"),
        Triple("wake", "الاستيقاظ", "Waking")
    )

    fun label(key: String, arabic: Boolean): String {
        val entry = all.firstOrNull { it.first == key } ?: all.first()
        return if (arabic) entry.second else entry.third
    }
}

/**
 * The adhkar ship as one JSON asset, so the whole collection is there without a connection. The
 * texts follow the guide's list; they should be checked against Hisn al-Muslim before a release.
 */
class AdhkarRepository(private val assets: AssetManager) {

    private val mutex = Mutex()

    @Volatile
    private var cache: List<Dhikr>? = null

    suspend fun all(): List<Dhikr> {
        cache?.let { return it }
        return mutex.withLock {
            cache ?: withContext(Dispatchers.IO) {
                assets.open(ASSET).bufferedReader().use { parse(it.readText()) }
            }.also { cache = it }
        }
    }

    suspend fun byCategory(category: String): List<Dhikr> = all().filter { it.category == category }

    companion object {
        const val ASSET = "adhkar.json"

        fun parse(json: String): List<Dhikr> {
            val array = JSONArray(json)
            val out = ArrayList<Dhikr>(array.length())
            for (i in 0 until array.length()) {
                val o = array.optJSONObject(i) ?: continue
                val text = o.optString("text").trim()
                if (text.isEmpty()) continue
                out += Dhikr(
                    id = o.optInt("id", i + 1),
                    category = o.optString("category"),
                    text = text,
                    count = o.optInt("count", 1).coerceAtLeast(1),
                    source = o.optString("source")
                )
            }
            return out
        }
    }
}
