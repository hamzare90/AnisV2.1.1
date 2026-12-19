package com.anis.islamic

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
import com.anis.islamic.audio.PlayerHolder
import com.anis.islamic.ui.components.AnisBottomBar
import com.anis.islamic.ui.components.AnisTab
import com.anis.islamic.ui.screens.AzkarScreen
import com.anis.islamic.ui.screens.HomeScreen
import com.anis.islamic.ui.screens.LibraryScreen
import com.anis.islamic.ui.screens.ListeningScreen
import com.anis.islamic.ui.screens.PrayerScreen
import com.anis.islamic.ui.theme.AnisTheme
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
            var dark by remember { mutableStateOf(app.darkTheme) }
            var tab by remember { mutableStateOf(AnisTab.HOME) }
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
                        onTab = { tab = it }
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
    onTab: (AnisTab) -> Unit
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
            when (tab) {
                AnisTab.HOME -> HomeScreen(
                    app = app,
                    playback = playback,
                    dark = dark,
                    onToggleTheme = onToggleTheme,
                    onOpenListening = { onTab(AnisTab.LISTEN) },
                    onOpenPrayer = { onTab(AnisTab.PRAYER) },
                    onOpenAzkar = { onTab(AnisTab.AZKAR) }
                )
                AnisTab.LISTEN -> ListeningScreen(app = app, playback = playback)
                AnisTab.LIBRARY -> LibraryScreen(app = app, playback = playback, onOpenListening = { onTab(AnisTab.LISTEN) })
                AnisTab.PRAYER -> PrayerScreen(app = app)
                AnisTab.AZKAR -> AzkarScreen()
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
