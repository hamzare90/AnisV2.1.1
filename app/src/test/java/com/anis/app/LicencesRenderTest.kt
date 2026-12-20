package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The licences screen, reached the way a user reaches it: Settings, then the row. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LicencesRenderTest {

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

    private fun openLicences() {
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("home_settings").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("home_settings").performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("settings_licences").fetchSemanticsNodes().isNotEmpty() }
        // The row sits below the fold; scroll it into view before tapping, or the click lands nowhere.
        rule.onNodeWithTag("settings_licences").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("licences_root").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    @Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
    fun licencesArabic() {
        openLicences()
        shot("licences-ar.png")
    }

    @Test
    @Config(sdk = [34], qualifiers = "en-rUS-w412dp-h915dp-xxhdpi")
    fun licencesEnglish() {
        openLicences()
        shot("licences-en.png")
    }
}
