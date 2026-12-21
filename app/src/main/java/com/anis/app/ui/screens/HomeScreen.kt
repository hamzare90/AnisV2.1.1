package com.anis.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.audio.PlaybackState
import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.core.toClock
import com.anis.app.data.prayer.PrayerTimes
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.home.HomeUiState
import com.anis.app.ui.home.HomeViewModel
import com.anis.app.ui.theme.AnisTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcon
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

/**
 * Home leads with the prayer that is coming and how long is left, because that is the thing he opens
 * the app for. Everything else on the screen is one tap below it.
 */
@Composable
fun HomeRoute(
    app: AnisApp,
    playback: PlaybackState,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenTools: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(app))
    val state by vm.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        playback = playback,
        dark = dark,
        onToggleTheme = onToggleTheme,
        onOpenListening = onOpenListening,
        onOpenPrayer = onOpenPrayer,
        onOpenAzkar = onOpenAzkar,
        onOpenQuran = onOpenQuran,
        onOpenTools = onOpenTools,
        onOpenSettings = onOpenSettings
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    playback: PlaybackState,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenTools: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    // Our own month names in both languages: the device locale would otherwise print "19 décembre 2026"
    // inside an Arabic screen on a French phone.
    val today = if (arabic) {
        com.anis.app.core.Hijri.gregorianAr(LocalDate.now())
    } else {
        com.anis.app.core.Hijri.gregorianEn(LocalDate.now())
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("home_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = c.gold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(c.surface)
                    .clickable(onClick = onOpenSettings)
                    .testTag("home_settings"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    anisPainter(AnisIcons.Settings),
                    contentDescription = stringResource(R.string.settings_title),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        Spacer(Modifier.height(4.dp))
        val hijri = if (arabic) {
            com.anis.app.core.Hijri.formatAr(LocalDate.now())
        } else {
            com.anis.app.core.Hijri.formatEn(LocalDate.now())
        }
        // Two lines on purpose: at 12sp the Arabic-Indic zero is a single dot, so a mixed
        // "hijri · gregorian" line reads as one date and the day can be misread.
        Text(hijri, fontSize = 15.sp, color = c.gold)
        Text(today, fontSize = 12.sp, color = c.textSecondary)
        Spacer(Modifier.height(16.dp))

        NextPrayer(state.times, onOpenPrayer)

        if (state.times.hasLocation && state.times.entries.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            DayTimes(state.times, onOpenPrayer)
        }
        Spacer(Modifier.height(20.dp))

        // Continue listening
        GlassCard(modifier = Modifier.testTag("home_continue_card")) {
            Column {
                SectionTitle(stringResource(R.string.home_continue))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(c.purpleDeep)
                            .clickable { onOpenListening() }
                            .testTag("home_continue_play"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(anisPainter(AnisIcons.Play), contentDescription = null)
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playback.title.ifBlank { stringResource(R.string.home_continue_none) },
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = playback.subtitle.ifBlank { stringResource(R.string.home_continue_hint) },
                            fontSize = 12.sp,
                            color = c.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.home_tools))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "tasbih" to R.string.tasbih_title,
                "qibla" to R.string.qibla_title,
                "hijri" to R.string.hijri_title
            ).forEach { (route, label) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        // surface, not surfaceElevated: on the light theme the elevated tone is within a
                        // hair of the page and the chip disappeared. The hairline holds it in both.
                        .background(c.surface)
                        .border(1.dp, c.glassBorder, RoundedCornerShape(16.dp))
                        .clickable { onOpenTools(route) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("home_tool_$route"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(label), fontSize = 12.sp, color = c.gold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        SectionTitle(stringResource(R.string.home_services))
        val tiles = listOf(
            Triple(R.string.home_tile_quran, R.string.home_tile_quran_sub, AnisIcons.Quran),
            Triple(R.string.home_tile_ambience, R.string.home_tile_ambience_sub, AnisIcons.Ambience),
            Triple(R.string.home_tile_adhan, R.string.home_tile_adhan_sub, AnisIcons.Prayer),
            Triple(R.string.home_tile_azkar, R.string.home_tile_azkar_sub, AnisIcons.Adhkar),
            Triple(R.string.home_tile_qibla, R.string.home_tile_qibla_sub, AnisIcons.Qibla),
            Triple(R.string.home_tile_night, R.string.home_tile_night_sub, AnisIcons.Night)
        )
        tiles.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { (title, subtitle, icon) ->
                    val onClick: () -> Unit = when (title) {
                        R.string.home_tile_quran -> onOpenQuran
                        R.string.home_tile_azkar -> onOpenAzkar
                        R.string.home_tile_qibla -> { { onOpenTools("qibla") } }
                        R.string.home_tile_adhan -> onOpenPrayer
                        R.string.home_tile_night -> onToggleTheme
                        else -> onOpenListening
                    }
                    Tile(
                        title = stringResource(title),
                        subtitle = stringResource(subtitle),
                        icon = icon,
                        highlighted = title == R.string.home_tile_quran,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(if (title == R.string.home_tile_quran) "home_tile_quran" else "home_tile"),
                        onClick = onClick
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * The hero. With a location it is the next prayer, its time and the countdown, all one tap from the
 * full list; without one it says so and offers the fix instead of showing an empty card.
 */
@Composable
private fun NextPrayer(times: PrayerTimes, onOpenPrayer: () -> Unit) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    val next = times.next
    if (!times.hasLocation || next == null) {
        GlassCard(modifier = Modifier.testTag("home_set_location").clickable(onClick = onOpenPrayer)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(c.purpleDeep),
                    contentAlignment = Alignment.Center
                ) { Image(anisPainter(AnisIcons.Location), contentDescription = null) }
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_set_location_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        stringResource(R.string.home_set_location_body),
                        fontSize = 12.sp,
                        color = c.textSecondary
                    )
                }
            }
        }
        return
    }
    GlassCard(modifier = Modifier.testTag("home_hero").clickable(onClick = onOpenPrayer)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(c.purpleDeep),
                    contentAlignment = Alignment.Center
                ) { Image(anisPainter(AnisIcons.Prayer), contentDescription = null) }
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_next_prayer),
                        fontSize = 12.sp,
                        color = c.textSecondary
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            prayerName(next.prayer, arabic),
                            style = MaterialTheme.typography.headlineSmall,
                            color = c.textPrimary
                        )
                        if (times.nextIsTomorrow) {
                            Text(
                                " · " + stringResource(R.string.prayer_tomorrow),
                                fontSize = 12.sp,
                                color = c.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(clock(next), style = MaterialTheme.typography.titleLarge, color = c.gold)
                    Text(
                        // A countdown, not a clock time: Latin digits so it reads the same as the time
                        // above it instead of mixing two digit sets in one card.
                        text = stringResource(R.string.prayer_remaining) + " " + times.remaining.toClock(),
                        fontSize = 12.sp,
                        color = c.gold,
                        modifier = Modifier.testTag("home_hero_countdown")
                    )
                }
            }
            val city = times.city
            if (!city.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(city, fontSize = 11.sp, color = c.textSecondary, modifier = Modifier.testTag("home_city"))
            }
        }
    }
}

/** Today's six times in one row, so the shape of the day is readable at a glance. */
@Composable
private fun DayTimes(times: PrayerTimes, onOpenPrayer: () -> Unit) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .clickable(onClick = onOpenPrayer)
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag("home_day_row"),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        times.entries.forEach { entry ->
            val isNext = times.next?.let { it.prayer == entry.prayer && it.time == entry.time } == true
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("home_day_${entry.prayer.key}")
            ) {
                Text(
                    prayerName(entry.prayer, arabic),
                    fontSize = 11.sp,
                    color = if (isNext) c.gold else c.textSecondary,
                    fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    clock(entry),
                    fontSize = 13.sp,
                    color = if (isNext) c.gold else c.textPrimary
                )
            }
        }
    }
}

private fun prayerName(prayer: Prayer, arabic: Boolean): String = if (arabic) prayer.ar else prayer.en

private fun clock(entry: PrayerTimeEntry): String =
    entry.time.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))

@Composable
private fun Tile(
    title: String,
    subtitle: String,
    icon: AnisIcon,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = AnisTheme.colors
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .height(112.dp)
            .clip(shape)
            .background(if (highlighted) Brush.verticalGradient(listOf(c.purpleDeep, c.surface)) else Brush.verticalGradient(listOf(c.surface, c.surfaceElevated)))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Image(anisPainter(icon), contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1)
        Text(subtitle, fontSize = 11.sp, color = c.textSecondary, maxLines = 1)
    }
}
