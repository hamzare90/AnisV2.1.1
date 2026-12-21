package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.getOrNull
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The adhkar screen after two taps on the first card, Arabic. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AzkarRenderTest {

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
    fun adhkarWithACountedDhikr() {
        rule.waitForIdle()
        // Counts persist between runs, so clear the two cards this test counts before the screen loads.
        val app = rule.activity.application as AnisApp
        val today = java.time.LocalDate.now().toEpochDay()
        kotlinx.coroutines.runBlocking {
            app.settings.setAdhkarCount(today, 1, 0)
            app.settings.setAdhkarCount(today, 2, 0)
        }
        rule.onNodeWithTag("nav_azkar").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("azkar_card_1").fetchSemanticsNodes().isNotEmpty()
        }
        // The first dhikr is said once; the second three times, so two taps show it part way.
        rule.onNodeWithTag("azkar_card_1").performClick()
        rule.onNodeWithTag("azkar_card_2").performClick()
        rule.onNodeWithTag("azkar_card_2").performClick()
        val text = rule.onNodeWithTag("azkar_count_2", useUnmergedTree = true).fetchSemanticsNode().config
            .getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)
            ?.joinToString { it.text }
        // Latin digits: Arabic-Indic zero is a single dot, so an untouched counter read as "٠ / ٠"
        // and looked empty. The counter is LTR so the order is count-then-target in both locales.
        org.junit.Assert.assertEquals("two taps should count two of three", "2 / 3", text)
        val persisted = kotlinx.coroutines.runBlocking { app.settings.adhkarCounts(today) }
        org.junit.Assert.assertEquals("card 2 should be saved as 2", 2, persisted[2])
        shot("azkar-ar.png")
    }
}
