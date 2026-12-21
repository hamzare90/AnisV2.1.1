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

/** Tasbih, qibla, hijri and settings, opened the way the user opens them. Arabic. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ToolsRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        val dir = System.getProperty("anis.screenshot.dir")?.takeIf { it.isNotBlank() }?.let(::File) ?: return
        rule.waitForIdle()
        val bmp = rule.runOnIdle {
            val view = rule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also {
                view.draw(Canvas(it))
            }
        }
        File(dir, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun open(tag: String, rootTag: String) {
        rule.onNodeWithTag(tag).performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag(rootTag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun theShellScreens() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitForTag("home_root")
        shot("home-ar-dark-shell.png")
        rule.onNodeWithTag("nav_more").performClick()
        rule.waitForTag("more_root")
        shot("more-ar.png")
        rule.onNodeWithTag("nav_quran").performClick()
        rule.waitForTag("quran_root")
        // The mushaf is parsed off the main thread; the index is not what this render is about until
        // the first surah row exists.
        rule.waitForTag("quran_surah_1")
        shot("quran-index-ar.png")
    }

    @Test
    fun tasbihQiblaHijriAndSettings() {
        val app = rule.activity.application as AnisApp
        runBlocking {
            app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء")
            app.settings.setTasbih(0)
        }
        rule.waitForIdle()

        open("home_tool_tasbih", "tasbih_root")
        repeat(7) { rule.onNodeWithTag("tasbih_target").performClick() }
        shot("tasbih-ar.png")
        rule.onNodeWithTag("tasbih_back").performClick()

        open("home_tool_qibla", "qibla_root")
        shot("qibla-ar.png")
        rule.onNodeWithTag("qibla_back").performClick()

        open("home_tool_hijri", "hijri_root")
        shot("hijri-ar.png")
        rule.onNodeWithTag("hijri_back").performClick()

        open("home_settings", "settings_root")
        shot("settings-ar.png")
        // Scrolled to the Asr madhab, the prayers that ring, the theme switch and the credits.
        rule.onNodeWithTag("settings_root").performTouchInput { swipeUp() }
        rule.waitForIdle()
        shot("settings-ar-scrolled.png")
    }
}
