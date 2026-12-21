package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.theme.AnisTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The icon sheet. One family means every icon has to be checked as a set, at the sizes it is used at,
 * not one screen at a time: an icon that reads at 28dp can turn to mush at 16dp.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconsRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val sheet = listOf(
        "home" to AnisIcons.Home,
        "home·f" to AnisIcons.HomeFilled,
        "quran" to AnisIcons.Quran,
        "quran·f" to AnisIcons.QuranFilled,
        "adhkar" to AnisIcons.Adhkar,
        "adhkar·f" to AnisIcons.AdhkarFilled,
        "more" to AnisIcons.More,
        "prayer" to AnisIcons.Prayer,
        "qibla" to AnisIcons.Qibla,
        "tasbih" to AnisIcons.Tasbih,
        "calendar" to AnisIcons.Calendar,
        "alarm" to AnisIcons.Alarm,
        "night" to AnisIcons.Night,
        "headphones" to AnisIcons.Headphones,
        "ambience" to AnisIcons.Ambience,
        "play" to AnisIcons.Play,
        "pause" to AnisIcons.Pause,
        "next" to AnisIcons.Next,
        "previous" to AnisIcons.Previous,
        "download" to AnisIcons.Download,
        "check" to AnisIcons.Check,
        "queue" to AnisIcons.Queue,
        "heart" to AnisIcons.Heart,
        "heart·f" to AnisIcons.HeartFilled,
        "share" to AnisIcons.Share,
        "settings" to AnisIcons.Settings,
        "search" to AnisIcons.Search,
        "back" to AnisIcons.Back,
        "chevron" to AnisIcons.Chevron,
        "location" to AnisIcons.Location,
        "plus" to AnisIcons.Plus,
        "minus" to AnisIcons.Minus,
        "refresh" to AnisIcons.Refresh
    )

    @Test
    fun theIconSheet() {
        rule.setContent {
            AnisTheme(dark = true) {
                val c = AnisTheme.colors
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(c.background)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sheet.chunked(6).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (name, id) -> Cell(name, id) }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(16.dp, 20.dp, 24.dp, 28.dp).forEach { size ->
                            Icon(painterResource(AnisIcons.Quran), null, Modifier.size(size), tint = AnisTheme.colors.gold)
                            Spacer(Modifier.width(10.dp))
                        }
                    }
                }
            }
        }
        val dir = System.getProperty("anis.screenshot.dir")?.takeIf { it.isNotBlank() }?.let(::File) ?: return
        rule.waitForIdle()
        val bmp = rule.runOnIdle {
            val view = rule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(dir, "icons-sheet.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Cell(name: String, id: Int) {
        val c = AnisTheme.colors
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(58.dp)) {
            Icon(painterResource(id), contentDescription = null, tint = c.gold, modifier = Modifier.size(28.dp))
            Text(name, fontSize = 8.sp, color = c.textSecondary, maxLines = 1)
        }
    }
}
