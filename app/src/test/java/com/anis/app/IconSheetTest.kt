package com.anis.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The icon sheet, as a deliverable: every icon of the family at the size it is judged at, named, on the
 * dark ground it will live on. It is rendered, never hand-composed, so what is approved is what ships.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconSheetTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val sheet = listOf(
        "home" to R.drawable.ic_g_home,
        "home · solid" to R.drawable.ic_g_home_solid,
        "quran" to R.drawable.ic_g_quran,
        "quran · solid" to R.drawable.ic_g_quran_solid,
        "adhkar" to R.drawable.ic_g_adhkar,
        "adhkar · solid" to R.drawable.ic_g_adhkar_solid,
        "more" to R.drawable.ic_g_more,
        "more · solid" to R.drawable.ic_g_more_solid,
        "prayer" to R.drawable.ic_g_prayer,
        "qibla" to R.drawable.ic_g_qibla,
        "tasbih" to R.drawable.ic_g_tasbih,
        "calendar" to R.drawable.ic_g_calendar,
        "alarm" to R.drawable.ic_g_alarm,
        "night" to R.drawable.ic_g_night,
        "headphones" to R.drawable.ic_g_headphones,
        "ambience" to R.drawable.ic_g_ambience,
        "play" to R.drawable.ic_g_play,
        "pause" to R.drawable.ic_g_pause,
        "next" to R.drawable.ic_g_next,
        "previous" to R.drawable.ic_g_previous,
        "download" to R.drawable.ic_g_download,
        "check" to R.drawable.ic_g_check,
        "queue" to R.drawable.ic_g_queue,
        "heart" to R.drawable.ic_g_heart,
        "heart · solid" to R.drawable.ic_g_heart_solid,
        "share" to R.drawable.ic_g_share,
        "settings" to R.drawable.ic_g_settings,
        "search" to R.drawable.ic_g_search,
        "back" to R.drawable.ic_g_back,
        "chevron" to R.drawable.ic_g_chevron,
        "location" to R.drawable.ic_g_location,
        "plus" to R.drawable.ic_g_plus,
        "minus" to R.drawable.ic_g_minus,
        "refresh" to R.drawable.ic_g_refresh
    )

    @Test
    fun theFamily() {
        rule.setContent {
            // The sheet is judged left to right whatever the app's language is.
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color(0xFF0B1220))
                    .padding(horizontal = 14.dp, vertical = 16.dp)
            ) {
                Text(
                    "Anis · icon family",
                    color = androidx.compose.ui.graphics.Color(0xFFF5EFE1),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "34 vectors · 24dp grid · two-tone gold",
                    color = androidx.compose.ui.graphics.Color(0xFFA9A6C0),
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(12.dp))
                sheet.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { (name, id) -> Cell(name, id) }
                    }
                    Spacer(Modifier.height(2.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "at 24 · 20 · 16 dp",
                    color = androidx.compose.ui.graphics.Color(0xFFA9A6C0),
                    fontSize = 10.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf(28.dp, 24.dp, 20.dp, 16.dp).forEach { size ->
                        Image(
                            painter = painterResource(R.drawable.ic_g_quran),
                            contentDescription = null,
                            modifier = Modifier.size(size)
                        )
                        Spacer(Modifier.width(10.dp))
                        Image(
                            painter = painterResource(R.drawable.ic_g_home),
                            contentDescription = null,
                            modifier = Modifier.size(size)
                        )
                        Spacer(Modifier.width(14.dp))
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
        File(dir, "icon-sheet-v2.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Cell(name: String, id: Int) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(60.dp)
                .clip(RoundedCornerShape(12.dp))
                .padding(vertical = 4.dp)
        ) {
            Image(
                painter = painterResource(id),
                contentDescription = null,
                modifier = Modifier.size(34.dp)
            )
            Text(
                name,
                color = androidx.compose.ui.graphics.Color(0xFF8E8BA6),
                fontSize = 8.sp,
                maxLines = 1
            )
        }
    }
}
