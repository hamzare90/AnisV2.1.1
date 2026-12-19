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

/** The same screens on a small phone and in landscape, where the bottom bar is most likely to clip. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SmallAndLandscapeRenderTest {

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

    private fun waitFor(tag: String) {
        rule.waitUntil(10_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun seed() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        rule.waitForIdle()
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rSA-w360dp-h640dp-xxhdpi")
    fun smallPhoneArabic() {
        seed()
        waitFor("home_root")
        shot("home-ar-small.png")
        rule.onNodeWithTag("nav_azkar").performClick()
        waitFor("azkar_root")
        shot("azkar-ar-small.png")
        rule.onNodeWithTag("nav_prayer").performClick()
        waitFor("prayer_root")
        shot("prayer-ar-small.png")
    }

    @Test
    @Config(sdk = [34], qualifiers = "en-rUS-w915dp-h412dp-xxhdpi")
    fun landscapeEnglish() {
        seed()
        waitFor("home_root")
        shot("home-en-landscape.png")
        rule.onNodeWithTag("nav_prayer").performClick()
        waitFor("prayer_root")
        shot("prayer-en-landscape.png")
        rule.onNodeWithTag("nav_azkar").performClick()
        waitFor("azkar_root")
        shot("azkar-en-landscape.png")
    }
}
