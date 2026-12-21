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

/** The prayer screen as a new user sees it, then with a city saved. Arabic. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PrayerRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    companion object {
        /** The render must not depend on whatever zone the build machine happens to be in. */
        @JvmStatic
        @org.junit.BeforeClass
        fun pinCasablanca() {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Africa/Casablanca"))
        }
    }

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
    fun prayerScreenWithAndWithoutALocation() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.clearLocation() }
        rule.waitForIdle()
        rule.openPrayerFromHome()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithTag("prayer_set_location").fetchSemanticsNodes().isNotEmpty()
        }
        shot("prayer-setup-ar.png")

        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitUntil(5_000) {
            rule.onAllNodesWithTag("prayer_hero").fetchSemanticsNodes().isNotEmpty()
        }
        shot("prayer-ar.png")

        // Scrolled down: the method chips and the per-prayer minute editor.
        rule.onNodeWithTag("prayer_root").performTouchInput { swipeUp() }
        rule.waitForIdle()
        shot("prayer-tools-ar.png")
    }
}
