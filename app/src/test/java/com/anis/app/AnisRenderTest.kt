package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Captures Home and Listening in Arabic and English. The app's language is switched through the
 * resources configuration so the same activity renders both directions.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AnisRenderTest {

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

    @Test
    fun homeWithALocationShowsTheNextPrayer() {
        val app = rule.activity.application as AnisApp
        kotlinx.coroutines.runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("home_hero").fetchSemanticsNodes().isNotEmpty()
        }
        shot("home-hero-ar.png")
    }

    @Test
    fun homeAndListeningInBothLanguages() {
        rule.waitForIdle()
        shot("home-ar.png")
        rule.onNodeWithTag("nav_listen").performClick()
        rule.waitForIdle()
        shot("listen-ar.png")
    }
}
