package com.anis.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.anis.app.AnisApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** The alarm lands here: start the adhan service, then re-book the coming days. */
class AdhanReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER) ?: return
        runCatching {
            ContextCompat.startForegroundService(
                context,
                Intent(context, AdhanService::class.java).putExtra(AdhanScheduler.EXTRA_PRAYER, key)
            )
        }
        val app = context.applicationContext as? AnisApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                app.adhanScheduler.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_ADHAN = "com.anis.app.ADHAN_ALARM"
    }
}
