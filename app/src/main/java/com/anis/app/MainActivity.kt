package com.anis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.anis.app.audio.PlayerHolder
import com.anis.app.ui.components.AnisBottomBar
import com.anis.app.ui.components.AnisTab
import com.anis.app.ui.screens.AzkarScreen
import com.anis.app.ui.screens.HomeScreen
import com.anis.app.ui.screens.LibraryScreen
import com.anis.app.ui.screens.ListeningScreen
import com.anis.app.ui.screens.PrayerScreen
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AnisApp
        // The session service cannot be bound in a JVM render harness; the app always binds.
        if (!android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)) {
            PlayerHolder.connect(this)
        }
        setContent {
            // Notifications are how an adhan reaches the user; ask once, on Android 13 and later.
            val notifPermission = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { }
            LaunchedEffect(Unit) {
                val needs = android.os.Build.VERSION.SDK_INT >= 33 &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                if (needs && !android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)) {
                    notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            var dark by remember { mutableStateOf(app.darkTheme) }
            var tab by remember { mutableStateOf(AnisTab.HOME) }
            // Non-null while the reader is open; it sits over the tabs so the bottom bar keeps its place.
            var readerSurah by remember { mutableStateOf<Int?>(null) }
            // "tasbih" | "qibla" | "hijri" | "settings" while one of those is open over the tabs.
            var route by remember { mutableStateOf<String?>(null) }
            AnisTheme(dark = dark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnisRoot(
                        app = app,
                        dark = dark,
                        onToggleTheme = {
                            dark = !dark
                            app.darkTheme = dark
                        },
                        tab = tab,
                        onTab = { tab = it },
                        readerSurah = readerSurah,
                        onOpenSurah = { s, _ -> readerSurah = s },
                        onCloseReader = { readerSurah = null },
                        route = route,
                        onRoute = { route = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnisRoot(
    app: AnisApp,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    tab: AnisTab,
    onTab: (AnisTab) -> Unit,
    readerSurah: Int?,
    onOpenSurah: (Int, Int) -> Unit,
    onCloseReader: () -> Unit,
    route: String?,
    onRoute: (String?) -> Unit
) {
    val playback by PlayerHolder.state.collectAsState()
    // The controller is polled while the app is on screen; the service keeps playing regardless.
    LaunchedEffect(Unit) {
        while (true) {
            PlayerHolder.refresh()
            delay(500)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 96.dp)) {
            if (route != null) {
                when (route) {
                    "tasbih" -> com.anis.app.ui.screens.TasbihScreen(app = app, onBack = { onRoute(null) })
                    "qibla" -> com.anis.app.ui.screens.QiblaScreen(app = app, onBack = { onRoute(null) })
                    "hijri" -> com.anis.app.ui.screens.HijriScreen(app = app, onBack = { onRoute(null) })
                    "settings" -> com.anis.app.ui.screens.SettingsScreen(
                        app = app,
                        dark = dark,
                        onToggleTheme = onToggleTheme,
                        onBack = { onRoute(null) }
                    )
                }
            } else if (readerSurah != null) {
                com.anis.app.ui.screens.QuranScreen(
                    app = app,
                    surah = readerSurah?.takeIf { it > 0 },
                    onOpenSurah = onOpenSurah,
                    onBack = onCloseReader
                )
            } else when (tab) {
                AnisTab.HOME -> HomeScreen(
                    app = app,
                    playback = playback,
                    dark = dark,
                    onToggleTheme = onToggleTheme,
                    onOpenListening = { onTab(AnisTab.LISTEN) },
                    onOpenPrayer = { onTab(AnisTab.PRAYER) },
                    onOpenAzkar = { onTab(AnisTab.AZKAR) },
                    onOpenQuran = { onOpenSurah(0, 1) },
                    onOpenTools = { onRoute(it) },
                    onOpenSettings = { onRoute("settings") }
                )
                AnisTab.LISTEN -> ListeningScreen(app = app, playback = playback)
                AnisTab.LIBRARY -> LibraryScreen(app = app, playback = playback, onOpenListening = { onTab(AnisTab.LISTEN) })
                AnisTab.PRAYER -> PrayerScreen(app = app)
                AnisTab.AZKAR -> AzkarScreen(app)
            }
        }
        AnisBottomBar(
            selected = tab,
            onSelect = onTab,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
        )
    }
}
