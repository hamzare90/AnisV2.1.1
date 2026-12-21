package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The light theme, which the gold-on-dark icons do not get for free: the two tones are baked into the
 * vectors, so they have a second colourway and this is where it is judged on a light surface.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LightModeRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        val dir = System.getProperty("anis.screenshot.dir")?.takeIf { it.isNotBlank() }?.let(::File) ?: return
        rule.waitForIdle()
        val bmp = rule.runOnIdle {
            val view = rule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(dir, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun theShellInLightMode() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        app.darkTheme = false
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        rule.waitForTag("home_root")
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("home_hero").fetchSemanticsNodes().isNotEmpty()
        }
        shot("home-ar-light.png")

        rule.openFromMore("more_settings", "settings_root")
        shot("settings-ar-light.png")
        rule.onNodeWithTag("nav_more").performClick()
        rule.waitForTag("more_root")
        shot("more-ar-light.png")

        rule.onNodeWithTag("nav_quran").performClick()
        rule.waitForTag("quran_root")
        // The mushaf is parsed off the main thread; the index is not what this render is about until
        // the first surah row exists.
        rule.waitForTag("quran_surah_1")
        shot("quran-index-ar-light.png")

        rule.openPrayerFromHome()
        shot("prayer-ar-light.png")
        rule.onNodeWithTag("prayer_root").performTouchInput { swipeUp() }
        rule.waitForIdle()
        shot("prayer-tools-ar-light.png")
    }
}
