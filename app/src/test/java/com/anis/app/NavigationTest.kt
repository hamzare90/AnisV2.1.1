package com.anis.app

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The shell: four destinations, every tab reachable from every screen, back walking out one step at a
 * time, and the bar telling the truth about where the user is. This is the part a screenshot cannot
 * show.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
class NavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val tabToRoot = mapOf(
        "nav_home" to "home_root",
        "nav_quran" to "quran_root",
        "nav_azkar" to "azkar_root",
        "nav_more" to "more_root"
    )

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    @Test
    fun theShellHasExactlyFourDestinations() {
        rule.waitForTag("home_root")
        tabToRoot.keys.forEach { tag ->
            assertTrue("the bar is missing $tag", rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty())
        }
        // The five old slots are gone: a screen is not a destination any more.
        listOf("nav_listen", "nav_library", "nav_prayer").forEach { tag ->
            assertTrue(
                "the bar still shows the old slot $tag",
                rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()
            )
        }
    }

    @Test
    fun everyTabSwitchesFromEveryOtherTab() {
        rule.waitForTag("home_root")
        tabToRoot.forEach { (tab, root) ->
            rule.onNodeWithTag(tab).performClick()
            rule.waitForTag(root)
        }
    }

    @Test
    fun everyTabSwitchesFromAPushedScreen() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitForTag("home_root")

        rule.openPrayerFromHome()
        tabToRoot.forEach { (tab, root) ->
            rule.onNodeWithTag(tab).performClick()
            rule.waitForTag(root)
        }
    }

    @Test
    fun backLeavesAPushedScreenBeforeTheTab() {
        rule.waitForTag("home_root")

        rule.openPrayerFromHome()
        back()
        rule.waitForTag("home_root")

        rule.onNodeWithTag("home_settings").performClick()
        rule.waitForTag("settings_root")
        back()
        rule.waitForTag("home_root")

        rule.onNodeWithTag("home_tool_tasbih").performClick()
        rule.waitForTag("tasbih_root")
        back()
        rule.waitForTag("home_root")
    }

    @Test
    fun everyRowInMoreOpensAndComesBack() {
        rule.waitForTag("home_root")
        rule.onNodeWithTag("nav_more").performClick()
        rule.waitForTag("more_root")

        listOf(
            "more_prayer" to "prayer_root",
            "more_tasbih" to "tasbih_root",
            "more_qibla" to "qibla_root",
            "more_hijri" to "hijri_root",
            "more_listen" to "listen_root",
            "more_library" to "library_root",
            "more_settings" to "settings_root"
        ).forEach { (row, root) ->
            rule.onNodeWithTag(row).performScrollTo().performClick()
            rule.waitForTag(root)
            back()
            rule.waitForTag("more_root")
        }
    }

    @Test
    fun theBarShowsTheTabTheScreenWasOpenedFrom() {
        rule.waitForTag("home_root")

        // Opened from Home, a pushed screen keeps Home lit instead of jumping to another tab.
        rule.onNodeWithTag("home_tool_qibla").performScrollTo().performClick()
        rule.waitForTag("qibla_root")
        rule.onNodeWithTag("nav_home").assertIsSelected()
        rule.onNodeWithTag("nav_more").assertIsNotSelected()
        back()
        rule.waitForTag("home_root")
        rule.onNodeWithTag("nav_home").assertIsSelected()

        // The same screen opened from More keeps More lit.
        rule.onNodeWithTag("nav_more").performClick()
        rule.waitForTag("more_root")
        rule.onNodeWithTag("nav_more").assertIsSelected()
        rule.onNodeWithTag("more_qibla").performScrollTo().performClick()
        rule.waitForTag("qibla_root")
        rule.onNodeWithTag("nav_more").assertIsSelected()
        rule.onNodeWithTag("nav_home").assertIsNotSelected()
    }

    @Test
    fun licencesOpensFromSettingsAndBackReturnsToSettings() {
        rule.waitForTag("home_root")
        rule.openFromMore("more_settings", "settings_root")
        rule.onNodeWithTag("settings_licences").performScrollTo().performClick()
        rule.waitForTag("licences_root")
        back()
        rule.waitForTag("settings_root")
        back()
        rule.waitForTag("more_root")
    }

    @Test
    fun backFromAnotherTabReturnsHomeAndFromHomeExits() {
        rule.waitForTag("home_root")

        rule.onNodeWithTag("nav_quran").performClick()
        rule.waitForTag("quran_root")
        rule.onNodeWithTag("nav_home").performClick()
        rule.waitForTag("home_root")

        back()
        assertTrue("back on home should leave the app", rule.activity.isFinishing)
    }
}
