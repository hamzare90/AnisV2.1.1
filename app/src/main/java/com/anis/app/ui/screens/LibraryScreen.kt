package com.anis.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.audio.PlaybackState
import com.anis.app.data.SurahNames
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcons

@Composable
fun LibraryScreen(
    app: AnisApp,
    playback: PlaybackState,
    onOpenListening: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val c = AnisTheme.colors
    var favourites by remember { mutableStateOf(app.favourites().sorted()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("library_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                Icon(
                    painterResource(AnisIcons.Back),
                    contentDescription = stringResource(R.string.back),
                    tint = c.textSecondary,
                    modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("library_back")
                )
                Spacer(Modifier.size(12.dp))
            }
            Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle(stringResource(R.string.library_favourites))
        if (favourites.isEmpty()) {
            GlassCard {
                Column {
                    Text(stringResource(R.string.library_empty), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.library_empty_hint), fontSize = 12.sp, color = c.textSecondary)
                    TextButton(onClick = onOpenListening) { Text(stringResource(R.string.nav_listen)) }
                }
            }
        } else {
            favourites.forEach { number ->
                GlassCard(modifier = Modifier.padding(vertical = 4.dp).clickable { onOpenSurah(number) }) {
                    Text(SurahNames.name(number), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.library_favourites) + " · " + number,
                        fontSize = 11.sp,
                        color = c.textSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
