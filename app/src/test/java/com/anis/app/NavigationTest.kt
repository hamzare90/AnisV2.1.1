package com.anis.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Every tab works from every screen, and back walks out one step at a time. This is the part of the
 * navigation that a screenshot cannot show.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
class NavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val tabToRoot = mapOf(
        "nav_prayer" to "prayer_root",
        "nav_azkar" to "azkar_root",
        "nav_library" to "library_root",
        "nav_home" to "home_root"
    )

    private fun waitFor(tag: String) {
        rule.waitUntil(10_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    @Test
    fun everyTabSwitchesFromTheSurahReader() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitForIdle()
        waitFor("home_root")

        // Open the reader from home, then leave it through each tab in turn.
        rule.onNodeWithTag("home_tile_quran").performClick()
        waitFor("quran_root")
        tabToRoot.forEach { (tab, root) ->
            rule.onNodeWithTag(tab).performClick()
            waitFor(root)
        }
    }

    @Test
    fun everyTabSwitchesFromTheListeningScreen() {
        rule.waitForIdle()
        waitFor("home_root")
        rule.onNodeWithTag("nav_listen").performClick()
        rule.waitForIdle()
        tabToRoot.forEach { (tab, root) ->
            rule.onNodeWithTag(tab).performClick()
            waitFor(root)
            if (root != "library_root") rule.onNodeWithTag("nav_listen").performClick()
            rule.waitForIdle()
        }
    }

    @Test
    fun backLeavesTheReaderAndTheSecondaryScreensBeforeTheApp() {
        rule.waitForIdle()
        waitFor("home_root")

        rule.onNodeWithTag("home_tile_quran").performClick()
        waitFor("quran_root")
        back()
        waitFor("home_root")

        rule.onNodeWithTag("home_settings").performClick()
        waitFor("settings_root")
        back()
        waitFor("home_root")

        rule.onNodeWithTag("home_tool_tasbih").performClick()
        waitFor("tasbih_root")
        back()
        waitFor("home_root")
    }

    @Test
    fun backFromAnotherTabReturnsHomeAndFromHomeExits() {
        rule.waitForIdle()
        waitFor("home_root")

        rule.onNodeWithTag("nav_prayer").performClick()
        waitFor("prayer_root")
        back()
        waitFor("home_root")

        back()
        assertTrue("back on home should leave the app", rule.activity.isFinishing)
    }
}
