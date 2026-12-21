package com.anis.app.alarm

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * The exact-alarm permission. From Android 12 an app that wants an alarm to fire at the exact minute
 * has to be granted this, and without it [AlarmManager.setAndAllowWhileIdle] fires somewhere inside a
 * window instead. The scheduler already falls back to the inexact call, so a missing grant never
 * breaks anything, but the adhan can then arrive a few minutes late, which is the whole point of the
 * feature. This is the one place that reads and requests the grant.
 */
object ExactAlarm {

    fun allowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        return am.canScheduleExactAlarms()
    }

    /** The system screen that grants it, scoped to this app where the OEM allows scoping. */
    fun requestIntent(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
}
