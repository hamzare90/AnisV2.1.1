package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Tasbih, qibla, hijri and settings, opened the way the user opens them. English. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-rUS-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ToolsRenderEnglishTest {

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
    fun tasbihQiblaHijriAndSettings() {
        val app = rule.activity.application as AnisApp
        runBlocking {
            app.settings.setLocation(33.5731, -7.5898, "Casablanca")
            app.settings.setTasbih(0)
        }
        rule.waitForIdle()

        open("home_tool_tasbih", "tasbih_root")
        repeat(7) { rule.onNodeWithTag("tasbih_target").performClick() }
        shot("tasbih-en.png")
        rule.onNodeWithTag("tasbih_back").performClick()

        open("home_tool_qibla", "qibla_root")
        shot("qibla-en.png")
        rule.onNodeWithTag("qibla_back").performClick()

        open("home_tool_hijri", "hijri_root")
        shot("hijri-en.png")
        rule.onNodeWithTag("hijri_back").performClick()

        open("home_settings", "settings_root")
        shot("settings-en.png")
    }
}
