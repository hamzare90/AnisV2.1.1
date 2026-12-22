package com.anis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.anis.app.audio.PlayerHolder
import com.anis.app.ui.components.AnisBottomBar
import com.anis.app.ui.components.AnisTab
import com.anis.app.ui.screens.AzkarScreen
import com.anis.app.ui.screens.HomeRoute
import com.anis.app.ui.screens.LibraryScreen
import com.anis.app.ui.screens.ListeningScreen
import com.anis.app.ui.screens.MoreScreen
import com.anis.app.ui.screens.PrayerRoute
import com.anis.app.ui.theme.AnisTheme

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
            // Navigation Compose owns what is on screen. The bar, the system back gesture and the
            // screens all read and write this one controller, so they cannot disagree, and the back
            // gesture gets the platform's predictive animation instead of a hand-rolled pop.
            val nav = androidx.navigation.compose.rememberNavController()
            AnisTheme(dark = dark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnisRoot(
                        app = app,
                        dark = dark,
                        nav = nav,
                        onToggleTheme = {
                            dark = !dark
                            app.darkTheme = dark
                        }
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
    PRAYER("prayer", AnisTab.MORE),
    LISTENING("listen", AnisTab.MORE),
    LIBRARY("library", AnisTab.MORE),
    TASBIH("tasbih", AnisTab.MORE),
    QIBLA("qibla", AnisTab.MORE),
    HIJRI("hijri", AnisTab.MORE),
    SETTINGS("settings", AnisTab.MORE),
    LICENCES("licences", AnisTab.MORE);

    companion object {
        fun fromKey(key: String): AppScreen? = entries.firstOrNull { it.key == key }
    }
}


@Composable
private fun AnisRoot(
    app: AnisApp,
    dark: Boolean,
    nav: androidx.navigation.NavHostController,
    onToggleTheme: () -> Unit
) {
    // The player publishes its own state; nothing here polls it.
    val playback by PlayerHolder.state.collectAsState()

    // The bar floats over the content, so the content is padded by the bar's height plus the system
    // navigation inset: nothing can sit under the gesture bar or the three-button row.
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val barHeight = 72.dp + 32.dp
    val colours = AnisTheme.colors

    // Which slot the bar shows lit: the tab route, or the tab a pushed screen belongs to.
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val selectedTab = when (route) {
        ROUTE_HOME -> AnisTab.HOME
        ROUTE_QURAN -> AnisTab.QURAN
        ROUTE_ADHKAR -> AnisTab.ADHKAR
        ROUTE_MORE -> AnisTab.MORE
        ROUTE_SCREEN, ROUTE_READER -> entry?.arguments?.getString("from")
            ?.let { name -> AnisTab.entries.firstOrNull { it.name == name } }
            ?: AnisTab.HOME
        else -> AnisTab.HOME
    }

    fun onTab(tab: AnisTab) {
        // A tab is a root: Home is where every other tab sits, so back from a tab returns home
        // rather than leaving the app.
        val target = when (tab) {
            AnisTab.HOME -> ROUTE_HOME
            AnisTab.QURAN -> ROUTE_QURAN
            AnisTab.ADHKAR -> ROUTE_ADHKAR
            AnisTab.MORE -> ROUTE_MORE
        }
        nav.navigate(target) {
            popUpTo(ROUTE_HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    // The originating tab travels in the route: a pushed screen keeps the tab it was opened from
    // lit, which is what the old hand-rolled stack did.
    fun push(screen: AppScreen) = nav.navigate("screen/${screen.key}?from=${selectedTab.name}")
    fun openSurah(surah: Int) = nav.navigate("reader/$surah?from=${selectedTab.name}")
    val back: () -> Unit = { nav.popBackStack() }

    Box(modifier = Modifier.fillMaxSize()) {
        com.anis.app.ui.components.AnisBackground()
        // On a wide or landscape screen the column stops growing at 720dp and stays centred, so a
        // card cannot stretch past the edge or leave a dead margin on one side. The extra 16dp keeps
        // the last card of a scrolling screen clear of the bar when it is scrolled to the end.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = barHeight + navBottom + 16.dp)
                // The fade is drawn by the viewport itself, at its own bottom edge: as a sibling it
                // needed the same padding expression twice and drifted off the cut line.
                .drawWithContent {
                    drawContent()
                    val fade = 56.dp.toPx()
                    drawRect(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(androidx.compose.ui.graphics.Color.Transparent, colours.backgroundBottom),
                            startY = size.height - fade,
                            endY = size.height
                        ),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - fade),
                        size = androidx.compose.ui.geometry.Size(size.width, fade)
                    )
                },
            contentAlignment = androidx.compose.ui.Alignment.TopCenter
        ) {
            Box(modifier = Modifier.fillMaxHeight().widthIn(max = 720.dp)) {
                androidx.navigation.compose.NavHost(
                    navController = nav,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(ROUTE_HOME) {
                        HomeRoute(
                            app = app,
                            playback = playback,
                            dark = dark,
                            onToggleTheme = onToggleTheme,
                            onOpenListening = { push(AppScreen.LISTENING) },
                            onOpenPrayer = { push(AppScreen.PRAYER) },
                            onOpenAzkar = { onTab(AnisTab.ADHKAR) },
                            onOpenQuran = { onTab(AnisTab.QURAN) },
                            onOpenTools = { key -> AppScreen.fromKey(key)?.let { push(it) } },
                            onOpenSettings = { push(AppScreen.SETTINGS) }
                        )
                    }
                    composable(ROUTE_QURAN) {
                        com.anis.app.ui.screens.QuranScreen(
                            app = app,
                            surah = null,
                            onOpenSurah = { s, _ -> openSurah(s) },
                            onBack = { onTab(AnisTab.HOME) }
                        )
                    }
                    composable(ROUTE_ADHKAR) { AzkarScreen(app) }
                    composable(ROUTE_MORE) {
                        com.anis.app.ui.screens.MoreScreen(onOpen = { screen -> push(screen) })
                    }
                    composable(ROUTE_READER) { readerEntry ->
                        val surah = readerEntry.arguments?.getString("surah")?.toIntOrNull() ?: 0
                        com.anis.app.ui.screens.QuranScreen(
                            app = app,
                            surah = surah.takeIf { it > 0 },
                            onOpenSurah = { s, _ -> openSurah(s) },
                            onBack = back
                        )
                    }
                    composable(ROUTE_SCREEN) { screenEntry ->
                        when (AppScreen.fromKey(screenEntry.arguments?.getString("key").orEmpty())) {
                            AppScreen.PRAYER -> PrayerRoute(app = app)
                            AppScreen.LISTENING -> ListeningScreen(app = app, playback = playback, onBack = back)
                            AppScreen.LIBRARY -> LibraryScreen(
                                app = app,
                                playback = playback,
                                onOpenListening = { push(AppScreen.LISTENING) },
                                onOpenSurah = { s -> openSurah(s) },
                                onBack = back
                            )
                            AppScreen.TASBIH -> com.anis.app.ui.screens.TasbihScreen(app = app, onBack = back)
                            AppScreen.QIBLA -> com.anis.app.ui.screens.QiblaScreen(app = app, onBack = back)
                            AppScreen.HIJRI -> com.anis.app.ui.screens.HijriScreen(app = app, onBack = back)
                            AppScreen.SETTINGS -> com.anis.app.ui.screens.SettingsScreen(
                                app = app,
                                dark = dark,
                                onToggleTheme = onToggleTheme,
                                onBack = back,
                                onOpenLicences = { push(AppScreen.LICENCES) }
                            )
                            AppScreen.LICENCES -> com.anis.app.ui.screens.LicencesScreen(onBack = back)
                            null -> Unit
                        }
                    }
                }
            }
        }
        AnisBottomBar(
            selected = selectedTab,
            onSelect = { onTab(it) },
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .padding(bottom = navBottom)
        )
    }
}

/** Routes. A tab is a root route; a pushed screen carries its key. */
private const val ROUTE_HOME = "tab/home"
private const val ROUTE_QURAN = "tab/quran"
private const val ROUTE_ADHKAR = "tab/adhkar"
private const val ROUTE_MORE = "tab/more"
private const val ROUTE_READER = "reader/{surah}?from={from}"
private const val ROUTE_SCREEN = "screen/{key}?from={from}"
