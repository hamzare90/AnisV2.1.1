package com.anis.app

import com.anis.app.core.Reciters
import com.anis.app.core.Resume
import com.anis.app.data.download.AudioSource
import com.anis.app.data.download.DownloadState
import com.anis.app.data.download.SurahDownloads
import com.anis.app.data.download.SurahKey
import com.anis.app.data.settings.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The offline path: a downloaded surah plays from disk with no network at all, and a restart comes back
 * to the right reciter, the right surah and the right moment. The source here never touches a socket.
 */
class OfflineResumeTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private class OfflineSource : AudioSource {
        var calls = 0
        override fun fetch(url: String, target: File, onProgress: (Long, Long) -> Unit): Long {
            calls++
            target.writeBytes(ByteArray(4096))
            onProgress(4096, 4096)
            return 4096
        }
    }

    private val alafasy = Reciters.byId("alafasy")
    private val husary = Reciters.byId("husary")

    @Test
    fun afterARestartTheRightReciterAndTheRightFileComeBack() = runBlocking {
        val root = tmp.newFolder("quran")
        val source = OfflineSource()
        val first = SurahDownloads(root, source)
        val key = SurahKey(alafasy.id, 18)
        first.download(key, alafasy.surahUrl(18))
        repeat(100) { if (first.stateOf(key) is DownloadState.Done) return@repeat; Thread.sleep(20) }

        // The app is killed and started again: a fresh instance over the same directory, no network.
        val second = SurahDownloads(root, OfflineSource())
        second.scan(listOf(key, SurahKey(husary.id, 18)))

        assertTrue(second.isDownloaded(key))
        assertEquals(
            second.fileFor(key).absolutePath,
            second.playableFor(key, alafasy.surahUrl(18))
        )
        // The other reciter's copy was never fetched, so it still streams.
        assertEquals(husary.surahUrl(18), second.playableFor(SurahKey(husary.id, 18), husary.surahUrl(18)))
    }

    @Test
    fun resumeReturnsThePositionOfTheRecordingThatOwnsIt() {
        val positions = mapOf(
            SettingsRepository.resumeKey(alafasy.id, 18) to 754_000L,
            SettingsRepository.resumeKey(husary.id, 36) to 41_000L
        )
        assertEquals(754_000L, Resume.startAt(positions, alafasy.id, 18))
        assertEquals(41_000L, Resume.startAt(positions, husary.id, 36))
        // A reciter that has never played this surah starts at the beginning, offline or not.
        assertEquals(0L, Resume.startAt(positions, husary.id, 18))
        assertEquals(0L, Resume.startAt(positions, alafasy.id, 36))
    }

    @Test
    fun theDownloadedFileIsPreferredEvenWhenTheNetworkIsGone() = runBlocking {
        val root = tmp.newFolder("quran2")
        val m = SurahDownloads(root, OfflineSource())
        val key = SurahKey(husary.id, 1)
        m.download(key, husary.surahUrl(1))
        repeat(100) { if (m.stateOf(key) is DownloadState.Done) return@repeat; Thread.sleep(20) }
        val playable = m.playableFor(key, husary.surahUrl(1))
        assertTrue("a downloaded surah must not need the network", playable.startsWith("/"))
        assertTrue(File(playable).isFile)
    }
}
