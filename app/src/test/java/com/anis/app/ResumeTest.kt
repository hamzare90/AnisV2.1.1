package com.anis.app

import com.anis.app.core.Reciters
import com.anis.app.core.Resume
import com.anis.app.data.settings.SettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A saved position belongs to one recording and must never be applied to another. */
class ResumeTest {

    private val alafasy = Reciters.byId("alafasy")
    private val husary = Reciters.byId("husary")

    @Test
    fun theSameRecordingResumesWhereItStopped() {
        val positions = mapOf(SettingsRepository.resumeKey(alafasy.id, 18) to 754_000L)
        assertEquals(754_000L, Resume.startAt(positions, alafasy.id, 18))
        assertTrue(Resume.continues(positions, alafasy.id, 18))
    }

    @Test
    fun switchingReciterStartsTheSurahFromTheBeginning() {
        val positions = mapOf(SettingsRepository.resumeKey(alafasy.id, 18) to 754_000L)
        // Husary's recording of the same surah is a different length, so his timestamp is not ours.
        assertEquals(0L, Resume.startAt(positions, husary.id, 18))
        assertFalse(Resume.continues(positions, husary.id, 18))
    }

    @Test
    fun anotherSurahOfTheSameReciterAlsoStartsAtTheBeginning() {
        val positions = mapOf(SettingsRepository.resumeKey(alafasy.id, 18) to 754_000L)
        assertEquals(0L, Resume.startAt(positions, alafasy.id, 19))
    }

    @Test
    fun theKeyCannotCollideBetweenReciters() {
        assertEquals("alafasy|18", SettingsRepository.resumeKey(alafasy.id, 18))
        assertEquals("husary|18", SettingsRepository.resumeKey(husary.id, 18))
    }

    @Test
    fun twoRecitersKeepTheirOwnPositionsSideBySide() {
        val positions = mapOf(
            SettingsRepository.resumeKey(alafasy.id, 2) to 120_000L,
            SettingsRepository.resumeKey(husary.id, 2) to 98_000L
        )
        assertEquals(120_000L, Resume.startAt(positions, alafasy.id, 2))
        assertEquals(98_000L, Resume.startAt(positions, husary.id, 2))
    }
}
