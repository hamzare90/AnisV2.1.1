package com.anis.app

import com.anis.app.data.quran.QuranRepository
import com.anis.app.data.quran.stripTashkeel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

/** The bundled text is the whole Quran: these tests read the real asset. */
class QuranRepositoryTest {

    private fun assetReader(): BufferedReader {
        val file = java.io.File("src/main/assets/${QuranRepository.ASSET}")
        assertTrue("asset missing at ${file.absolutePath}", file.exists())
        return file.bufferedReader()
    }

    @Test
    fun theWholeQuranIsThere() {
        val ayahs = QuranRepository.parse(assetReader())
        assertEquals("6236 ayahs", 6236, ayahs.size)
        assertEquals("first ayah is Al-Fatiha 1", 1, ayahs.first().number)
        assertEquals("last ayah is An-Nas 6", 6236, ayahs.last().number)
        assertEquals(114, ayahs.map { it.surah }.distinct().size)
        assertTrue("no empty text", ayahs.none { it.text.isBlank() })
        // Al-Baqarah is the longest surah and An-Nas the shortest.
        assertEquals(286, ayahs.count { it.surah == 2 })
        assertEquals(6, ayahs.count { it.surah == 114 })
        assertEquals("Al-Fatiha starts with the basmala", true, ayahs.first().text.startsWith("بِسْمِ"))
    }

    @Test
    fun numbersAreConsistentAcrossSurahs() {
        val ayahs = QuranRepository.parse(assetReader())
        ayahs.groupBy { it.surah }.forEach { (surah, list) ->
            assertEquals("surah $surah numbering", (1..list.size).toList(), list.map { it.numberInSurah })
        }
        assertEquals("running numbers are 1..6236", (1..6236).toList(), ayahs.map { it.number })
    }

    @Test
    fun searchIgnoresDiacritics() {
        val ayahs = QuranRepository.parse(assetReader())
        val needle = "الرحمن".stripTashkeel()
        val hits = ayahs.filter { it.text.stripTashkeel().contains(needle) }
        assertTrue("expected many matches, got ${hits.size}", hits.size > 20)
        assertEquals("الرحمن", needle)
    }

    @Test
    fun theBasmalaIsNotRepeatedInsideTheFirstAyah() {
        val ayahs = QuranRepository.parse(assetReader())
        val firstOfBaqarah = ayahs.first { it.surah == 2 && it.numberInSurah == 1 }
        assertTrue("Al-Baqarah 1 should start with the letters, not the basmala: ${firstOfBaqarah.text}",
            !firstOfBaqarah.text.stripTashkeel().startsWith("بسماللهالرحمنالرحيم"))
        val fatiha1 = ayahs.first { it.surah == 1 && it.numberInSurah == 1 }
        assertTrue("Al-Fatiha 1 is the basmala itself", fatiha1.text.stripTashkeel().startsWith("بسماللهالرحمنالرحيم"))
    }

    @Test
    fun parseSkipsMalformedLines() {
        val parsed = QuranRepository.parse(
            StringReader("1\t1\t1\ttext one\nbroken line\n2\t1\t8\ttext two\n").buffered()
        )
        assertEquals(2, parsed.size)
        assertEquals("text two", parsed[1].text)
    }

    @Test
    fun recitationUrlUsesTheRunningNumber() {
        assertEquals(
            "https://cdn.islamic.network/quran/audio/128/ar.alafasy/262.mp3",
            QuranRepository.recitationUrl(262)
        )
    }
}
