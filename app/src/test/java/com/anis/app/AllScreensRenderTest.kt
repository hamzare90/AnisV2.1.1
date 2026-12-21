package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Every screen the app has, in both themes, so the shell, the icons, the ground and the glass are
 * judged on all of them and not only on the four that were looked at while they were built.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AllScreensRenderTest {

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

    private fun walkAll(theme: String) {
        rule.waitForTag("home_root")
        shot("all-home-$theme.png")

        rule.onNodeWithTag("nav_azkar").performClick()
        rule.waitForTag("azkar_root")
        // The adhkar JSON is parsed off the main thread; wait for the first card, not the loading line.
        rule.waitForTag("azkar_card_1")
        shot("all-azkar-$theme.png")

        rule.onNodeWithTag("nav_quran").performClick()
        rule.waitForTag("quran_root")
        rule.waitForTag("quran_surah_1")
        shot("all-quran-index-$theme.png")
        rule.onNodeWithTag("quran_surah_1").performClick()
        rule.waitForTag("quran_ayah_list")
        shot("all-quran-reader-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()

        rule.openFromMore("more_listen", "listen_root")
        rule.waitForTag("listen_player_card")
        shot("all-listen-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForTag("more_root")

        rule.onNodeWithTag("more_library").performScrollTo().performClick()
        rule.waitForTag("library_root")
        shot("all-library-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForTag("more_root")

        rule.onNodeWithTag("more_tasbih").performScrollTo().performClick()
        rule.waitForTag("tasbih_root")
        shot("all-tasbih-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForTag("more_root")

        rule.onNodeWithTag("more_qibla").performScrollTo().performClick()
        rule.waitForTag("qibla_root")
        shot("all-qibla-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForTag("more_root")

        rule.onNodeWithTag("more_hijri").performScrollTo().performClick()
        rule.waitForTag("hijri_root")
        shot("all-hijri-$theme.png")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForTag("more_root")

        rule.openFromMore("more_settings", "settings_root")
        rule.onNodeWithTag("settings_licences").performScrollTo().performClick()
        rule.waitForTag("licences_root")
        shot("all-licences-$theme.png")
    }

    @Test
    fun everyScreenInTheDarkTheme() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        app.darkTheme = true
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        walkAll("dark")
    }

    @Test
    fun everyScreenInTheLightTheme() {
        val app = rule.activity.application as AnisApp
        runBlocking { app.settings.setLocation(33.5731, -7.5898, "الدار البيضاء") }
        app.darkTheme = false
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        walkAll("light")
    }
}
