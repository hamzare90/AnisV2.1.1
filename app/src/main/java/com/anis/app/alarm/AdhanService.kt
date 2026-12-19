package com.anis.app.alarm

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.anis.app.ADHAN_CHANNEL
import com.anis.app.MainActivity
import com.anis.app.R
import com.anis.app.core.Prayer

/**
 * Plays the adhan for the prayer that just came in, as a foreground service so Android does not kill
 * it, with a stop action in the notification.
 *
 * The recording itself is not in the repository: a licensed adhan.mp3 and adhan_fajr.mp3 belong in
 * res/raw (see docs/ADHAN_AUDIO.md). They are looked up by name at runtime, so dropping the two files
 * in is the whole change; until then the notification still fires, silently, for a minute.
 */
class AdhanService : Service() {

    private var player: MediaPlayer? = null
    private var focus: AudioFocusRequest? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val prayer = Prayer.fromKey(intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER)) ?: Prayer.DHUHR
        ServiceCompat.startForeground(
            this,
            NOTIF_ID,
            buildNotification(prayer),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        )
        play(prayer)
        return START_NOT_STICKY
    }

    private fun buildNotification(prayer: Prayer): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, AdhanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, ADHAN_CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_adhan)
            .setContentTitle(getString(R.string.adhan_notification_title, prayer.ar))
            .setContentText(getString(R.string.adhan_notification_body))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(open)
            .addAction(0, getString(R.string.adhan_stop), stop)
            .setOngoing(true)
            .build()
    }

    /** The raw resource for this prayer, or 0 when the recording has not been added yet. */
    private fun adhanResId(prayer: Prayer): Int {
        val name = if (prayer == Prayer.FAJR) "adhan_fajr" else "adhan"
        return resources.getIdentifier(name, "raw", packageName)
    }

    private fun play(prayer: Prayer) {
        player?.release()
        player = null
        val resId = adhanResId(prayer)
        if (resId == 0) {
            // No recording in res/raw yet: keep the notification up for a minute so the prayer is not
            // missed, then stand down. This is the only path until the audio files are supplied.
            handler.postDelayed({ stopSelf() }, NO_AUDIO_LINGER_MS)
            return
        }
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attrs)
            .build()
            .also { audioManager.requestAudioFocus(it) }
        runCatching {
            player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                resources.openRawResourceFd(resId).use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                setOnCompletionListener { stopSelf() }
                prepare()
                start()
            }
        }.onFailure { stopSelf() }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
        focus?.let { (getSystemService(Context.AUDIO_SERVICE) as AudioManager).abandonAudioFocusRequest(it) }
        super.onDestroy()
    }

    companion object {
        const val NOTIF_ID = 4001
        const val ACTION_STOP = "com.anis.app.STOP_ADHAN"
        private const val NO_AUDIO_LINGER_MS = 60_000L
    }
}
