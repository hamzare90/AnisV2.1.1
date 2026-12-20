package com.anis.app

import com.anis.app.data.download.AudioSource
import com.anis.app.data.download.DownloadState
import com.anis.app.data.download.SurahDownloads
import com.anis.app.data.download.SurahKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

/** Download, cancel, delete and resume, against a fake source so nothing touches the network. */
class SurahDownloadsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val key = SurahKey("alafasy", 1)

    /** Writes the requested number of bytes, then either succeeds or throws, as told. */
    private class FakeSource(
        private val bytes: Int = 2048,
        private val failAfter: Int? = null,
        private val block: Boolean = false
    ) : AudioSource {
        override fun fetch(url: String, target: File, onProgress: (Long, Long) -> Unit): Long {
            var written = 0L
            target.outputStream().use { out ->
                repeat(bytes / 512) {
                    if (failAfter != null && written >= failAfter) throw IOException("connection lost")
                    if (block) Thread.sleep(2_000)
                    out.write(ByteArray(512))
                    written += 512
                    onProgress(written, bytes.toLong())
                }
            }
            return written
        }
    }

    private fun manager(source: AudioSource) = SurahDownloads(tmp.newFolder("quran"), source)

    @Test
    fun aFinishedDownloadIsAFileAndSaysSo() = runBlocking {
        val m = manager(FakeSource(bytes = 2048))
        m.download(key, "https://example.test/001.mp3")
        val state = waitFor(m) { it is DownloadState.Done }
        assertTrue(state is DownloadState.Done)
        assertEquals(2048L, (state as DownloadState.Done).bytes)
        assertTrue(m.fileFor(key).isFile)
        assertFalse(File(m.fileFor(key).parentFile, "001.mp3.part").exists())
        assertTrue(m.isDownloaded(key))
    }

    @Test
    fun aFailedDownloadLeavesNothingBehind() = runBlocking {
        val m = manager(FakeSource(bytes = 4096, failAfter = 1024))
        m.download(key, "https://example.test/001.mp3")
        val state = waitFor(m) { it is DownloadState.Failed }
        assertTrue(state is DownloadState.Failed)
        assertFalse(m.fileFor(key).exists())
        assertFalse(File(m.fileFor(key).parentFile, "001.mp3.part").exists())
        assertEquals(0, m.downloadedCount())
    }

    @Test
    fun cancelRemovesTheHalfFileAndTheState() = runBlocking {
        val m = manager(FakeSource(bytes = 4096, block = true))
        m.download(key, "https://example.test/001.mp3")
        Thread.sleep(300)
        m.cancel(key)
        Thread.sleep(300)
        assertEquals(DownloadState.None, m.stateOf(key))
        assertFalse(File(m.fileFor(key).parentFile, "001.mp3.part").exists())
        assertFalse(m.fileFor(key).exists())
    }

    @Test
    fun deleteFreesTheSpaceAndAllowsADownloadAgain() = runBlocking {
        val m = manager(FakeSource(bytes = 1024))
        m.download(key, "https://example.test/001.mp3")
        waitFor(m) { it is DownloadState.Done }
        assertEquals(1024L, m.downloadedBytes())
        m.delete(key)
        assertEquals(DownloadState.None, m.stateOf(key))
        assertEquals(0L, m.downloadedBytes())
        m.download(key, "https://example.test/001.mp3")
        waitFor(m) { it is DownloadState.Done }
        assertTrue(m.isDownloaded(key))
    }

    @Test
    fun aDownloadedSurahPlaysFromDiskAndTheRestStream() = runBlocking {
        val m = manager(FakeSource(bytes = 512))
        assertEquals("https://example.test/001.mp3", m.playableFor(key, "https://example.test/001.mp3"))
        m.download(key, "https://example.test/001.mp3")
        waitFor(m) { it is DownloadState.Done }
        assertEquals(m.fileFor(key).absolutePath, m.playableFor(key, "https://example.test/001.mp3"))
    }

    @Test
    fun scanFindsWhatIsAlreadyOnDiskAfterARestart() = runBlocking {
        val root = tmp.newFolder("quran2")
        val first = SurahDownloads(root, FakeSource(bytes = 512))
        first.download(key, "https://example.test/001.mp3")
        waitFor(first) { it is DownloadState.Done }

        val afterRestart = SurahDownloads(root, FakeSource())
        afterRestart.scan(listOf(key, SurahKey("alafasy", 2)))
        assertTrue(afterRestart.isDownloaded(key))
        assertEquals(DownloadState.None, afterRestart.stateOf(SurahKey("alafasy", 2)))
    }

    private suspend fun waitFor(m: SurahDownloads, predicate: (DownloadState) -> Boolean): DownloadState {
        repeat(200) {
            val state = m.stateOf(key)
            if (predicate(state)) return state
            Thread.sleep(25)
        }
        return m.stateOf(key)
    }
}
