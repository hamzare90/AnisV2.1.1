package com.anis.app.data.download

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/** One surah of one reciter: the unit that is downloaded, played and deleted. */
data class SurahKey(val reciterId: String, val surah: Int)

sealed interface DownloadState {
    data object None : DownloadState
    data class Running(val bytes: Long, val total: Long) : DownloadState {
        val fraction: Float get() = if (total > 0) (bytes.toFloat() / total).coerceIn(0f, 1f) else 0f
    }
    data class Done(val bytes: Long) : DownloadState
    data class Failed(val reason: String) : DownloadState
}

/** Fetches bytes into a file and reports progress. Swapped for a fake in tests. */
interface AudioSource {
    /** Returns the number of bytes written. Throws on any failure. */
    fun fetch(url: String, target: File, onProgress: (read: Long, total: Long) -> Unit): Long
}

class HttpAudioSource : AudioSource {
    override fun fetch(url: String, target: File, onProgress: (Long, Long) -> Unit): Long {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            val total = connection.contentLengthLong
            var read = 0L
            connection.inputStream.use { input: InputStream ->
                target.outputStream().use { out ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        read += n
                        onProgress(read, total)
                    }
                }
            }
            if (read == 0L) throw IOException("empty response")
            return read
        } finally {
            connection.disconnect()
        }
    }
}

/**
 * Downloads surahs for offline listening and keeps the state of every one of them.
 *
 * A download writes to a .part file and is renamed only after the last byte arrives, so a cancelled
 * or failed download can never leave a file that looks finished. Deleting removes the file and its
 * .part if one is left over.
 */
class SurahDownloads(
    private val root: File,
    private val source: AudioSource = HttpAudioSource(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    /** Called once a download has landed, so its record can be written to the database. */
    private val onCompleted: (SurahKey, Long) -> Unit = { _, _ -> }
) {
    private val _states = MutableStateFlow<Map<SurahKey, DownloadState>>(emptyMap())
    val states: StateFlow<Map<SurahKey, DownloadState>> = _states.asStateFlow()

    private val jobs = mutableMapOf<SurahKey, Job>()

    private fun dir(reciterId: String) = File(root, reciterId).apply { mkdirs() }
    fun fileFor(key: SurahKey): File = File(dir(key.reciterId), "${key.surah.toString().padStart(3, '0')}.mp3")
    private fun partFor(key: SurahKey): File = File(dir(key.reciterId), "${key.surah.toString().padStart(3, '0')}.mp3.part")

    /** What is on disk right now, so a restart shows the truth rather than a stale map. */
    fun scan(keys: List<SurahKey>): Map<SurahKey, DownloadState> {
        val found = keys.associateWith { key ->
            val f = fileFor(key)
            if (f.isFile && f.length() > 0) DownloadState.Done(f.length()) else DownloadState.None
        }
        _states.update { current -> found + current.filterValues { it is DownloadState.Running } }
        return _states.value
    }

    fun stateOf(key: SurahKey): DownloadState = _states.value[key] ?: DownloadState.None

    fun isDownloaded(key: SurahKey): Boolean = stateOf(key) is DownloadState.Done

    fun download(key: SurahKey, url: String) {
        if (jobs[key]?.isActive == true) return
        if (isDownloaded(key)) return
        val part = partFor(key)
        part.delete()
        _states.update { it + (key to DownloadState.Running(0, 0)) }
        jobs[key] = scope.launch {
            try {
                val written = source.fetch(url, part) { read, total ->
                    _states.update { it + (key to DownloadState.Running(read, total)) }
                }
                val target = fileFor(key)
                if (target.exists()) target.delete()
                if (!part.renameTo(target)) throw IOException("could not move the finished file")
                _states.update { it + (key to DownloadState.Done(written)) }
                onCompleted(key, written)
            } catch (e: Exception) {
                // A half file is never kept: the next attempt starts clean.
                part.delete()
                _states.update { it + (key to DownloadState.Failed(e.message ?: "failed")) }
            } finally {
                jobs.remove(key)
            }
        }
    }

    fun cancel(key: SurahKey) {
        jobs.remove(key)?.cancel()
        partFor(key).delete()
        _states.update { it + (key to DownloadState.None) }
    }

    fun delete(key: SurahKey) {
        cancel(key)
        fileFor(key).delete()
        _states.update { it + (key to DownloadState.None) }
    }

    /** Bytes taken by every downloaded surah, for the space line in the UI. */
    fun downloadedBytes(): Long = root.walkTopDown().filter { it.isFile && it.extension == "mp3" }.sumOf { it.length() }

    fun downloadedCount(): Int = root.walkTopDown().count { it.isFile && it.extension == "mp3" }

    /** Removes every downloaded surah for one reciter. */
    fun deleteAll(reciterId: String) {
        jobs.filterKeys { it.reciterId == reciterId }.forEach { (key, _) -> cancel(key) }
        dir(reciterId).listFiles()?.forEach { it.delete() }
        _states.update { map -> map.filterKeys { it.reciterId != reciterId } }
    }

    /** The file to play: the downloaded copy when it exists, otherwise the streamed url. */
    fun playableFor(key: SurahKey, streamUrl: String): String =
        if (isDownloaded(key)) fileFor(key).absolutePath else streamUrl
}
