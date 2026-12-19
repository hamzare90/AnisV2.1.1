package com.anis.app

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.alarm.AdhanScheduler
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.settings.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config

/**
 * Books the real alarms through the platform AlarmManager (Robolectric's shadow) so a scheduler that
 * silently schedules nothing fails here instead of on someone's phone.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
class AdhanSchedulingTest {

    @Test
    fun reschedulingBooksAlarmsForTheComingDays() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val settings = SettingsRepository(ctx)
        val scheduler = AdhanScheduler(ctx, settings, PrayerRepository())

        runBlocking { settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        runBlocking { scheduler.rescheduleAll() }

        val am = ctx.getSystemService(AlarmManager::class.java)
        val booked = Shadows.shadowOf(am).scheduledAlarms
        // Three days at five prayers each, minus the ones already behind us today.
        assertTrue("nothing was booked", booked.isNotEmpty())
        assertTrue("booked ${booked.size}, expected at most 15", booked.size <= 15)
        assertTrue(
            "an alarm should be in the future",
            booked.any { it.triggerAtTime > System.currentTimeMillis() }
        )
    }

    @Test
    fun noLocationBooksNothing() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val settings = SettingsRepository(ctx)
        val scheduler = AdhanScheduler(ctx, settings, PrayerRepository())

        runBlocking { settings.clearLocation() }
        runBlocking { scheduler.rescheduleAll() }

        val am = ctx.getSystemService(AlarmManager::class.java)
        assertEquals(0, Shadows.shadowOf(am).scheduledAlarms.size)
    }
}
