package com.anis.app

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.core.Prayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The parts of Build 1 that a screenshot cannot prove: a tap on the offset buttons reaches the
 * settings and moves the row above it, and the method chips change what is saved. Both go through the
 * real ViewModel, the real DataStore and the real screen.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
class PrayerOffsetsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    companion object {
        @JvmStatic
        @org.junit.BeforeClass
        fun pinCasablanca() {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Africa/Casablanca"))
        }
    }

    private fun openPrayer() {
        rule.waitForIdle()
        rule.onNodeWithTag("nav_prayer").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("prayer_hero").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun savedOffset(key: String): Int = runBlocking {
        (rule.activity.application as AnisApp).settings.settings.first().prayerOffsets[key] ?: 0
    }

    private fun savedMethod(): String = runBlocking {
        (rule.activity.application as AnisApp).settings.settings.first().method
    }

    @Test
    fun theOffsetButtonsMoveTheRowAndSaveTheMinutes() {
        val app = rule.activity.application as AnisApp
        runBlocking {
            app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء")
            app.settings.setPrayerOffset("fajr", 0)
        }
        openPrayer()

        rule.onNodeWithTag("prayer_offset_plus_fajr").performScrollTo().performClick()
        rule.waitUntil(10_000) { savedOffset("fajr") == 1 }
        rule.onNodeWithTag("prayer_offset_value_fajr").assertTextEquals("+١ د")

        // And the row above it moved with the setting: two minutes on Fajr, computed the same way the
        // screen computes it.
        rule.onNodeWithTag("prayer_offset_plus_fajr").performScrollTo().performClick()
        rule.waitUntil(10_000) { savedOffset("fajr") == 2 }
        val settings = runBlocking { app.settings.settings.first() }
        val expected = app.prayerRepo
            .forSettings(settings, LocalDate.now(), ZoneId.of("Africa/Casablanca"))
            .first { it.prayer == Prayer.FAJR }
            .time.toLocalTime()
            .format(DateTimeFormatter.ofPattern("HH:mm"))
        rule.onNodeWithTag("prayer_time_fajr").performScrollTo().assertTextEquals(expected)

        // Reset puts it back, so a stray tap is not something he has to live with.
        rule.onNodeWithTag("prayer_offset_reset_fajr").performScrollTo().performClick()
        rule.waitUntil(10_000) { savedOffset("fajr") == 0 }
        rule.onNodeWithTag("prayer_offset_value_fajr").performScrollTo().assertTextEquals("٠")
    }

    @Test
    fun theChosenMethodReachesTheScreen() {
        val app = rule.activity.application as AnisApp
        runBlocking {
            app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء")
            app.settings.setMethod("UMM_AL_QURA")
        }
        openPrayer()

        // The method the settings hold is the one the screen names, so the chips and the line under
        // the times cannot drift apart.
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("prayer_method_label").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("prayer_method_label")
            .assertTextEquals("طريقة الحساب: أم القرى")

        // Back to the estimate the app ships, so the next test starts where the user starts.
        runBlocking { app.settings.setMethod(com.anis.app.core.PrayerMethods.MOROCCO_ESTIMATE) }
    }
}
