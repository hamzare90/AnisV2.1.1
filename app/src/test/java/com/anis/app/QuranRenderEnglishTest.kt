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

/** The reader, opened the way a user opens it: from the Quran tile on the home screen. English. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en-rUS-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class QuranRenderEnglishTest {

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
    fun quranIndexAndReader() {
        rule.waitForIdle()
        rule.onNodeWithTag("home_tile_quran").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("quran_surah_list").fetchSemanticsNodes().isNotEmpty()
        }
        shot("quran-index-en.png")

        rule.onNodeWithTag("quran_surah_2").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithTag("quran_ayah_list").fetchSemanticsNodes().isNotEmpty()
        }
        shot("quran-reader-en.png")
    }
}
