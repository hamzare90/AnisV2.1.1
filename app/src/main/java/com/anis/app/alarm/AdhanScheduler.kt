package com.anis.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.settings.SettingsRepository
import com.anis.app.data.settings.UserSettings
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Books one exact alarm per prayer for the next three days and re-books them whenever the location,
 * the settings or the clock change. The alarm only wakes the device; [AdhanService] does the audio.
 */
class AdhanScheduler(
    private val ctx: Context,
    private val settingsRepo: SettingsRepository,
    private val prayerRepo: PrayerRepository
) {
    private val am = ctx.getSystemService(AlarmManager::class.java)

    suspend fun rescheduleAll() {
        val s = settingsRepo.settings.first()
        val today = LocalDate.now()
        if (s.latitude == null || s.longitude == null) {
            // A previously saved location may have had alarms booked. Do not leave those active
            // after the user clears the location or revokes it from the app's settings.
            cancelScheduledAlarms(today)
            return
        }
        val now = ZonedDateTime.now()

        for (d in 0L..DAYS_AHEAD) {
            val date = today.plusDays(d)
            val entries = prayerRepo.forSettings(s, date, now.zone)
            entries.forEach { entry ->
                val code = requestCode(date, entry.prayer)
                val wanted = shouldRing(entry, s.adhanPrayers, now)
                if (wanted) schedule(code, entry, entry.time.toInstant().toEpochMilli()) else cancel(code)
            }
        }
    }

    /** Cancel the bounded window that this scheduler can have booked, including dates just passed. */
    private fun cancelScheduledAlarms(today: LocalDate) {
        alarmDatesToClear(today).forEach { date ->
            Prayer.entries.forEach { prayer -> cancel(requestCode(date, prayer)) }
        }
    }

    /** The alarms for a prayer that is switched on, is not sunrise, and has not passed yet. */
    private fun shouldRing(entry: PrayerTimeEntry, enabled: Set<String>, now: ZonedDateTime): Boolean =
        entry.prayer != Prayer.SUNRISE && entry.prayer.key in enabled && entry.time.isAfter(now)

    private fun pending(code: Int, prayer: Prayer?, flags: Int): PendingIntent? {
        val intent = Intent(ctx, AdhanReceiver::class.java)
            .setAction(AdhanReceiver.ACTION_ADHAN)
            .putExtra(EXTRA_PRAYER, prayer?.key)
        return PendingIntent.getBroadcast(ctx, code, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun schedule(code: Int, entry: PrayerTimeEntry, atMillis: Long) {
        val pi = pending(code, entry.prayer, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        runCatching {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun cancel(code: Int) {
        pending(code, null, PendingIntent.FLAG_NO_CREATE)?.let { am.cancel(it) }
    }

    companion object {
        const val EXTRA_PRAYER = "prayer"
        const val DAYS_AHEAD = 2L

        /** Request codes are stable per date and prayer so a re-book replaces the old alarm. */
        fun requestCode(date: LocalDate, prayer: Prayer): Int = (date.toEpochDay() * 10 + prayer.ordinal).toInt()

        /** Dates that can contain an outstanding alarm from the current or previous schedule window. */
        internal fun alarmDatesToClear(today: LocalDate): List<LocalDate> =
            (-DAYS_AHEAD..DAYS_AHEAD).map { today.plusDays(it) }

        /** The entries that deserve an alarm out of a day's times. */
        fun ringable(times: List<PrayerTimeEntry>, settings: UserSettings, now: ZonedDateTime): List<PrayerTimeEntry> =
            times.filter {
                it.prayer != Prayer.SUNRISE && it.prayer.key in settings.adhanPrayers && it.time.isAfter(now)
            }
    }
}
