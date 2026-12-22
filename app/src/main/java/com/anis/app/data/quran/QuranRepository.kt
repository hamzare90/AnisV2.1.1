package com.anis.app.data.quran

import android.content.res.AssetManager
import com.anis.app.data.SurahNames
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader

/** One ayah of the Uthmani text. [number] is the running 1..6236 number the recitation uses. */
data class Ayah(
    val surah: Int,
    val numberInSurah: Int,
    val number: Int,
    val text: String
)

/**
 * The full Uthmani text, bundled with the app and parsed once into memory. Reading works with the
 * radio off, from the first launch, and there is no database to migrate.
 *
 * The asset is one ayah per line: surah, ayah in surah, running number, then the text, tab separated.
 */
class QuranRepository(private val assets: AssetManager) {

    private val mutex = Mutex()

    @Volatile
    private var ayahs: List<Ayah>? = null

    suspend fun all(): List<Ayah> {
        ayahs?.let { return it }
        return mutex.withLock {
            ayahs ?: withContext(Dispatchers.IO) {
                assets.open(ASSET).bufferedReader().use { parse(it) }
            }.also { ayahs = it }
        }
    }

    suspend fun surah(number: Int): List<Ayah> = all().filter { it.surah == number }

    suspend fun ayah(number: Int): Ayah? = all().firstOrNull { it.number == number }

    /** Ayah counts for the surah list, in surah order. */
    suspend fun ayahCounts(): List<Int> {
        val counts = IntArray(SurahNames.count)
        all().forEach { if (it.surah in 1..counts.size) counts[it.surah - 1]++ }
        return counts.toList()
    }

    /**
     * Every match in the mushaf, in order. Paged by the caller: the result set for a common word
     * runs to hundreds of ayahs, which is more than one screen should build at once.
     */
    suspend fun searchAll(query: String): List<Ayah> {
        val needle = query.stripTashkeel()
        if (needle.length < 2) return emptyList()
        return all().filter { it.text.stripTashkeel().contains(needle) }
    }

    /** Diacritic-insensitive search over the whole text. */
    suspend fun search(query: String, limit: Int = 40): List<Ayah> {
        val needle = query.stripTashkeel()
        if (needle.length < 2) return emptyList()
        return all().asSequence()
            .filter { it.text.stripTashkeel().contains(needle) }
            .take(limit)
            .toList()
    }

    companion object {
        const val ASSET = "quran_uthmani.tsv"

        /** Recitation is per ayah, so the running number is the file name. */
        fun recitationUrl(number: Int, bitrate: Int = 128, reciter: String = "ar.alafasy"): String =
            "https://cdn.islamic.network/quran/audio/$bitrate/$reciter/$number.mp3"

        fun parse(reader: BufferedReader): List<Ayah> =
            reader.lineSequence().mapNotNull { line ->
                if (line.isBlank()) return@mapNotNull null
                val parts = line.split('\t', limit = 4)
                if (parts.size < 4) return@mapNotNull null
                val surah = parts[0].toIntOrNull() ?: return@mapNotNull null
                val inSurah = parts[1].toIntOrNull() ?: return@mapNotNull null
                val number = parts[2].toIntOrNull() ?: return@mapNotNull null
                Ayah(surah, inSurah, number, withoutBasmala(parts[3].trim(), surah, inSurah))
            }.toList()

        /**
         * In this edition the basmala is glued to the first ayah of every surah except Al-Fatiha,
         * where it is ayah 1 itself. The reader shows it once, above the surah, so it is dropped here.
         */
        fun withoutBasmala(text: String, surah: Int, numberInSurah: Int): String {
            if (surah == 1 || numberInSurah != 1) return text
            val words = text.split(' ')
            if (words.size <= BASMALA_WORDS) return text
            val head = words.take(BASMALA_WORDS).joinToString(" ").stripTashkeel()
            if (!head.startsWith("بسماللهالرحمنالرحيم")) return text
            return words.drop(BASMALA_WORDS).joinToString(" ").trim()
        }

        private const val BASMALA_WORDS = 4
    }
}

private val TASHKEEL = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

/** Removes the marks that differ between a typed query and the Uthmani text, and folds the alefs. */
fun String.stripTashkeel(): String = replace(TASHKEEL, "")
    .replace('أ', 'ا')
    .replace('إ', 'ا')
    .replace('آ', 'ا')
    .replace('ٱ', 'ا')
    .replace('ى', 'ي')
    .replace('ة', 'ه')
    .replace(" ", "")
