package com.anis.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.audio.PlaybackState
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun HomeScreen(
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
            Icon(
                Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.settings_title),
                tint = c.textSecondary,
                modifier = Modifier.size(24.dp).clickable(onClick = onOpenSettings).testTag("home_settings")
            )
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
        Spacer(Modifier.height(20.dp))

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
                        .background(c.surfaceElevated)
                        .clickable { onOpenTools(route) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("home_tool_$route"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(label), fontSize = 12.sp, color = c.gold)
                }
            }
        }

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
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.gold)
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

        SectionTitle(stringResource(R.string.home_services))
        val tiles = listOf(
            Triple(R.string.home_tile_quran, R.string.home_tile_quran_sub, Icons.Rounded.AutoStories),
            Triple(R.string.home_tile_ambience, R.string.home_tile_ambience_sub, Icons.Rounded.MusicNote),
            Triple(R.string.home_tile_adhan, R.string.home_tile_adhan_sub, Icons.Rounded.Mosque),
            Triple(R.string.home_tile_azkar, R.string.home_tile_azkar_sub, Icons.Rounded.Spa),
            Triple(R.string.home_tile_qibla, R.string.home_tile_qibla_sub, Icons.Rounded.Explore),
            Triple(R.string.home_tile_night, R.string.home_tile_night_sub, Icons.Rounded.DarkMode)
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

@Composable
private fun Tile(
    title: String,
    subtitle: String,
    icon: ImageVector,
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
        Icon(icon, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = if (highlighted) c.textPrimary else c.textPrimary, maxLines = 1)
        Text(subtitle, fontSize = 11.sp, color = if (highlighted) c.textSecondary else c.textSecondary, maxLines = 1)
    }
}
