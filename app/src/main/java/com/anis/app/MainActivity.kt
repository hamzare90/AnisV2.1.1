package com.anis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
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
            // One stack is the only source of truth for what is on screen. The bottom bar, the back
            // gesture and the screens all read and write this, so they cannot disagree.
            val stack = remember { mutableStateListOf<Dest>(Dest.Tab(AnisTab.HOME)) }
            val here = stack.last()
            AnisTheme(dark = dark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnisRoot(
                        app = app,
                        dark = dark,
                        onToggleTheme = {
                            dark = !dark
                            app.darkTheme = dark
                        },
                        here = here,
                        onTab = { tab ->
                            // A tab is a root: Home replaces the stack, any other tab sits on Home so
                            // back from it returns home rather than leaving the app.
                            stack.clear()
                            if (tab != AnisTab.HOME) stack.add(Dest.Tab(AnisTab.HOME))
                            stack.add(Dest.Tab(tab))
                        },
                        onPush = { stack.add(it) },
                        onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                        canGoBack = stack.size > 1
                    )
                }
            }
        }
    }
}

/**
 * The screens that are pushed over the tabs. A screen knows which tab it belongs to, so the bottom bar
 * can show the right destination while it is open instead of falling back to Home.
 */
enum class AppScreen(val key: String, val parentTab: AnisTab) {
    SETTINGS("settings", AnisTab.HOME),
    LICENCES("licences", AnisTab.HOME),
    TASBIH("tasbih", AnisTab.AZKAR),
    QIBLA("qibla", AnisTab.PRAYER),
    HIJRI("hijri", AnisTab.HOME);

    companion object {
        fun fromKey(key: String): AppScreen? = entries.firstOrNull { it.key == key }
    }
}

/** What is on screen. The stack of these is the app's whole navigation state. */
sealed interface Dest {
    data class Tab(val tab: AnisTab) : Dest
    data class Reader(val surah: Int) : Dest
    data class Screen(val screen: AppScreen) : Dest
}

@Composable
private fun AnisRoot(
    app: AnisApp,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    here: Dest,
    onTab: (AnisTab) -> Unit,
    onPush: (Dest) -> Unit,
    onBack: () -> Unit,
    canGoBack: Boolean
) {
    val playback by PlayerHolder.state.collectAsState()
    // The controller is polled while the app is on screen; the service keeps playing regardless.
    LaunchedEffect(Unit) {
        while (true) {
            PlayerHolder.refresh()
            delay(500)
        }
    }
    // Predictive back: the system asks before it finishes the activity, and every push answers it.
    BackHandler(enabled = canGoBack) { onBack() }

    // The bar floats over the content, so the content is padded by the bar's height plus the system
    // navigation inset: nothing can sit under the gesture bar or the three-button row.
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val barHeight = 72.dp + 32.dp
    val colours = AnisTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(colours.background, colours.backgroundBottom)
                )
            )
    ) {
        // On a wide or landscape screen the column stops growing at 720dp and stays centred, so a
        // card cannot stretch past the edge or leave a dead margin on one side. The extra 16dp keeps
        // the last card of a scrolling screen clear of the bar when it is scrolled to the end.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = barHeight + navBottom + 16.dp),
            contentAlignment = androidx.compose.ui.Alignment.TopCenter
        ) {
        Box(modifier = Modifier.fillMaxHeight().widthIn(max = 720.dp)) {
            when (here) {
                is Dest.Screen -> when (here.screen) {
                    AppScreen.TASBIH -> com.anis.app.ui.screens.TasbihScreen(app = app, onBack = onBack)
                    AppScreen.QIBLA -> com.anis.app.ui.screens.QiblaScreen(app = app, onBack = onBack)
                    AppScreen.HIJRI -> com.anis.app.ui.screens.HijriScreen(app = app, onBack = onBack)
                    AppScreen.SETTINGS -> com.anis.app.ui.screens.SettingsScreen(
                        app = app,
                        dark = dark,
                        onToggleTheme = onToggleTheme,
                        onBack = onBack,
                        onOpenLicences = { onPush(Dest.Screen(AppScreen.LICENCES)) }
                    )
                    AppScreen.LICENCES -> com.anis.app.ui.screens.LicencesScreen(onBack = onBack)
                }
                is Dest.Reader -> com.anis.app.ui.screens.QuranScreen(
                    app = app,
                    surah = here.surah.takeIf { it > 0 },
                    onOpenSurah = { s, _ -> onPush(Dest.Reader(s)) },
                    onBack = onBack
                )
                is Dest.Tab -> when (here.tab) {
                    AnisTab.HOME -> HomeScreen(
                    app = app,
                    playback = playback,
                    dark = dark,
                    onToggleTheme = onToggleTheme,
                        onOpenListening = { onTab(AnisTab.LISTEN) },
                        onOpenPrayer = { onTab(AnisTab.PRAYER) },
                        onOpenAzkar = { onTab(AnisTab.AZKAR) },
                        onOpenQuran = { onPush(Dest.Reader(0)) },
                        onOpenTools = { key ->
                            AppScreen.fromKey(key)?.let { onPush(Dest.Screen(it)) }
                        },
                        onOpenSettings = { onPush(Dest.Screen(AppScreen.SETTINGS)) }
                    )
                    AnisTab.LISTEN -> ListeningScreen(app = app, playback = playback)
                    AnisTab.LIBRARY -> LibraryScreen(
                        app = app,
                        playback = playback,
                        onOpenListening = { onTab(AnisTab.LISTEN) },
                        onOpenSurah = { s -> onPush(Dest.Reader(s)) }
                    )
                    AnisTab.PRAYER -> PrayerScreen(app = app)
                    AnisTab.AZKAR -> AzkarScreen(app)
                }
            }
        }
        }
        AnisBottomBar(
            selected = when (here) {
                is Dest.Tab -> here.tab
                is Dest.Screen -> here.screen.parentTab
                is Dest.Reader -> AnisTab.LIBRARY
            },
            onSelect = onTab,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .padding(bottom = navBottom)
        )
    }
}
