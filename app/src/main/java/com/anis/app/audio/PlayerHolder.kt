package com.anis.app.audio

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.anis.app.data.Track
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val connected: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queue: List<Track> = emptyList(),
    val index: Int = 0
)

/** Single connection to the playback service, shared by every screen. */
object PlayerHolder {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state

    private var controller: MediaController? = null
    private val queue = ArrayList<Track>()

    /**
     * Position updates come from here, not from a screen. While audio is playing this publishes every
     * [TICK_MS] so a progress bar moves; while it is paused nothing ticks at all, because a paused
     * player's position does not change. That replaces the 500 ms poll the UI used to run, which kept
     * running even when no player was on screen.
     */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var ticker: Job? = null

    fun connect(context: Context) {
        if (controller != null) return
        val token = SessionToken(context, ComponentName(context, AnisPlaybackService::class.java))
        val future = MediaController.Builder(context.applicationContext, token).buildAsync()
        future.addListener({
            val c = runCatching { future.get() }.getOrNull() ?: return@addListener
            controller = c
            c.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) startTicker() else stopTicker()
                    publish()
                }
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = publish()
                override fun onPlaybackStateChanged(playbackState: Int) = publish()
            })
            publish()
        }, MoreExecutors.directExecutor())
    }

    private fun publish() {
        val c = controller ?: return
        val items = c.mediaItemCount
        val idx = c.currentMediaItemIndex.coerceAtLeast(0)
        _state.value = PlaybackState(
            connected = true,
            isPlaying = c.isPlaying,
            title = c.currentMediaItem?.mediaMetadata?.title?.toString().orEmpty(),
            subtitle = c.currentMediaItem?.mediaMetadata?.artist?.toString().orEmpty(),
            positionMs = c.currentPosition.coerceAtLeast(0L),
            durationMs = c.duration.coerceAtLeast(0L),
            queue = queue.toList(),
            index = if (items == 0) 0 else idx
        )
    }

    private fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = scope.launch {
            while (isActive) {
                publish()
                delay(TICK_MS)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private const val TICK_MS = 500L

    fun play(tracks: List<Track>, startIndex: Int) {
        val c = controller ?: return
        queue.clear()
        queue.addAll(tracks)
        val items = tracks.map { track ->
            MediaItem.Builder()
                .setUri(track.url)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.surahName)
                        .setArtist(track.reciterName)
                        .build()
                )
                .build()
        }
        c.setMediaItems(items, startIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)), 0L)
        c.prepare()
        c.play()
        publish()
    }

    fun toggle() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
        publish()
    }

    fun seekTo(ms: Long) {
        controller?.seekTo(ms)
        publish()
    }

    fun next() {
        controller?.seekToNextMediaItem()
        publish()
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
        publish()
    }

    fun jumpTo(index: Int) {
        controller?.seekToDefaultPosition(index)
        controller?.play()
        publish()
    }
}
