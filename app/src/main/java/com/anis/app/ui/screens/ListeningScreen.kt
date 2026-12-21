package com.anis.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.audio.PlayerHolder
import com.anis.app.audio.PlaybackState
import com.anis.app.data.Reciter
import com.anis.app.data.SurahNames
import com.anis.app.data.Track
import com.anis.app.ui.components.BottomContentPadding
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcon
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

private fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    // Locale.ROOT keeps the digits Latin: in an Arabic locale %02d prints Arabic-Indic digits, and
    // a zero there is a single dot, so "00:00" read as four dots.
    return String.format(java.util.Locale.ROOT, "%02d:%02d", total / 60, total % 60)
}

@Composable
fun ListeningScreen(app: AnisApp, playback: PlaybackState, onBack: (() -> Unit)? = null) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var reciters by remember { mutableStateOf<List<Reciter>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var pickerFor by remember { mutableStateOf<Reciter?>(null) }
    var favourites by remember { mutableStateOf(app.favourites()) }
    var message by remember { mutableStateOf<String?>(null) }
    val appName = stringResource(R.string.app_name)

    suspend fun load() {
        loading = true
        failed = false
        // Never leave the list on a spinner: the request has its own timeout and a visible retry.
        val result = runCatching {
            kotlinx.coroutines.withTimeout(20_000) { app.recitersApi.reciters().getOrThrow() }
        }
        result.onSuccess { reciters = it }.onFailure { failed = true }
        loading = false
    }

    LaunchedEffect(Unit) { load() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("listen_root")) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                Image(
                    anisPainter(AnisIcons.Back),
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("listen_back")
                )
                Spacer(Modifier.size(12.dp))
            }
            Text(stringResource(R.string.listen_reciters), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(12.dp))

        // Player
        GlassCard(modifier = Modifier.testTag("listen_player_card")) {
            Column {
                Text(
                    text = playback.title.ifBlank { stringResource(R.string.listen_nothing) },
                    style = MaterialTheme.typography.titleLarge,
                    color = c.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = playback.subtitle,
                    fontSize = 12.sp,
                    color = c.textSecondary,
                    maxLines = 1
                )
                Spacer(Modifier.height(10.dp))
                val fraction = if (playback.durationMs > 0) {
                    (playback.positionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).testTag("listen_progress"),
                    color = c.purple,
                    trackColor = c.hairline
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatTime(playback.positionMs), fontSize = 12.sp, color = c.textSecondary, modifier = Modifier.testTag("listen_elapsed"))
                    Text(formatTime(playback.durationMs), fontSize = 12.sp, color = c.textSecondary, modifier = Modifier.testTag("listen_total"))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionButton(AnisIcons.Queue, stringResource(R.string.listen_queue), "listen_queue") {
                        message = context.getString(R.string.listen_queue) + ": " + playback.queue.size
                    }
                    ActionButton(
                        if (favourites.contains(currentSurah(playback))) AnisIcons.HeartSolid else AnisIcons.Heart,
                        stringResource(R.string.listen_favourite),
                        "listen_favourite"
                    ) {
                        val surah = currentSurah(playback)
                        if (surah > 0) {
                            app.toggleFavourite(surah)
                            favourites = app.favourites()
                        }
                    }
                    ActionButton(AnisIcons.Download, stringResource(R.string.listen_download), "listen_download") {
                        message = context.getString(R.string.listen_download_started)
                    }
                    ActionButton(AnisIcons.Share, stringResource(R.string.listen_share), "listen_share") {
                        val text = context.getString(
                            R.string.listen_share_text,
                            playback.title.ifBlank { appName },
                            playback.subtitle
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, context.getString(R.string.listen_share)))
                    }
                }
                Spacer(Modifier.height(10.dp))
                // A full-width pill instead of a 56dp circle parked in one corner: the circle left the
                // bottom third of the card as an empty band.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(MaterialTheme.shapes.large)
                        .background(c.purpleDeep)
                        .clickable { PlayerHolder.toggle() }
                        .testTag("listen_play_pause"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(anisPainter(if (playback.isPlaying) AnisIcons.Pause else AnisIcons.Play),
                        contentDescription = stringResource(if (playback.isPlaying) R.string.listen_pause else R.string.listen_play),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = stringResource(if (playback.isPlaying) R.string.listen_pause else R.string.listen_play),
                        fontSize = 15.sp,
                        color = c.gold
                    )
                }
                message?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, fontSize = 12.sp, color = c.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle(stringResource(R.string.listen_reciters))
        when {
            loading -> Text(stringResource(R.string.listen_loading), color = c.textSecondary)
            failed -> Column(modifier = Modifier.testTag("listen_offline")) {
                Text(stringResource(R.string.listen_error), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.listen_offline), fontSize = 12.sp, color = c.textSecondary)
                Text(stringResource(R.string.listen_offline_hint), fontSize = 12.sp, color = c.textSecondary)
                TextButton(onClick = { scope.launch { load() } }) { Text(stringResource(R.string.listen_retry)) }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("listen_reciter_list"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = BottomContentPadding)
            ) {
                items(reciters, key = { it.id }) { reciter ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { pickerFor = reciter }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(c.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(reciter.letter.take(1), color = c.gold, fontSize = 14.sp)
                        }
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reciter.name, color = c.textPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text(
                                reciter.moshafs.firstOrNull()?.name.orEmpty(),
                                fontSize = 11.sp,
                                color = c.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    pickerFor?.let { reciter ->
        val moshaf = reciter.moshafs.first()
        AlertDialog(
            onDismissRequest = { pickerFor = null },
            title = { Text(reciter.name) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(SurahNames.all()) { (number, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clickable {
                                    val tracks = (1..SurahNames.count).map { n ->
                                        Track(n, SurahNames.name(n), reciter.name, moshaf.surahUrl(n))
                                    }
                                    PlayerHolder.play(tracks, number - 1)
                                    app.saveLastTrack(name)
                                    pickerFor = null
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$number. $name", color = c.textPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerFor = null }) { Text(stringResource(R.string.listen_retry).let { "✕" }) }
            }
        )
    }
}

/** The surah the player is on, taken from the queue and the current index. */
private fun currentSurah(playback: PlaybackState): Int =
    playback.queue.getOrNull(playback.index)?.surahNumber ?: 0

@Composable
private fun ActionButton(icon: AnisIcon, label: String, tag: String, onClick: () -> Unit) {
    val c = AnisTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, modifier = Modifier.testTag(tag)) {
            Image(anisPainter(icon), contentDescription = label)
        }
        Text(label, fontSize = 10.sp, color = c.textSecondary, maxLines = 1)
    }
}
