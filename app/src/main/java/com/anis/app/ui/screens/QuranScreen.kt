package com.anis.app.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.audio.PlayerHolder
import com.anis.app.data.SurahNames
import com.anis.app.data.Track
import com.anis.app.data.quran.Ayah
import com.anis.app.data.quran.QuranRepository
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.components.BottomContentPadding
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcon
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

/**
 * The reader. The text ships inside the app, so this screen works with the radio off; the recitation
 * is streamed per ayah from cdn.islamic.network, which is the one part that needs a connection.
 */
@Composable
fun QuranScreen(
    app: AnisApp,
    surah: Int?,
    onOpenSurah: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    if (surah == null) {
        SurahIndex(app = app, onOpenSurah = onOpenSurah)
    } else {
        SurahReader(app = app, surah = surah, onBack = onBack)
    }
}

@Composable
private fun SurahIndex(app: AnisApp, onOpenSurah: (Int, Int) -> Unit) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())
    var counts by remember { mutableStateOf<List<Int>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching { app.quranRepo.ayahCounts() }
            .onSuccess { counts = it }
            .onFailure { failed = true }
        loading = false
    }

    // Typing is the search: the pager below re-reads the text, so the keyboard's search key only
    // needs to put the keyboard away.
    fun search() = Unit

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("quran_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.quran_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
                Text(stringResource(R.string.quran_offline_note), fontSize = 11.sp, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (settings.lastSurah > 0) {
            GlassCard(modifier = Modifier.testTag("quran_continue")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.quran_continue), fontSize = 12.sp, color = c.textSecondary)
                        Text(
                            text = stringResource(
                                R.string.quran_continue_at,
                                SurahNames.name(settings.lastSurah),
                                settings.lastAyah
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                    }
                    TextButton(onClick = { onOpenSurah(settings.lastSurah, settings.lastAyah) }) {
                        Text(stringResource(R.string.quran_open), color = c.gold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.quran_search_hint)) },
            singleLine = true,
            trailingIcon = { Image(anisPainter(AnisIcons.Search), contentDescription = null) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = c.gold,
                unfocusedBorderColor = c.surfaceElevated,
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary,
                focusedLabelColor = c.gold,
                unfocusedLabelColor = c.textSecondary,
                cursorColor = c.gold
            ),
            modifier = Modifier.fillMaxWidth().testTag("quran_search")
        )
        Spacer(Modifier.height(12.dp))

        when {
            loading -> Text(stringResource(R.string.quran_loading), color = c.textSecondary)
            failed -> Column {
                Text(stringResource(R.string.quran_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = {
                    failed = false
                    loading = true
                    scope.launch {
                        runCatching { app.quranRepo.ayahCounts() }
                            .onSuccess { counts = it }
                            .onFailure { failed = true }
                        loading = false
                    }
                }) { Text(stringResource(R.string.listen_retry)) }
            }
            query.isNotBlank() -> {
                // Results are paged: a common word matches hundreds of ayahs, and the list should
                // build the ones on screen, not all of them.
                val pager = remember(query) {
                    androidx.paging.Pager(
                        config = androidx.paging.PagingConfig(
                            pageSize = 20,
                            prefetchDistance = 10,
                            enablePlaceholders = false
                        ),
                        pagingSourceFactory = {
                            com.anis.app.data.quran.QuranSearchPagingSource(app.quranRepo, query.trim())
                        }
                    )
                }
                val found = pager.flow.collectAsLazyPagingItems()
                if (found.loadState.refresh is androidx.paging.LoadState.NotLoading && found.itemCount == 0) {
                    Text(stringResource(R.string.quran_no_results), color = c.textSecondary)
                } else {
                    SectionTitle(stringResource(R.string.quran_results))
                    LazyColumn(modifier = Modifier.testTag("quran_results")) {
                        items(found.itemCount, key = { index -> found.peek(index)?.number ?: index }) { index ->
                            val ayah = found[index] ?: return@items
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSurah(ayah.surah, ayah.numberInSurah) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = SurahNames.name(ayah.surah) + " · " + ayah.numberInSurah,
                                    fontSize = 11.sp,
                                    color = c.gold
                                )
                                Text(
                                    text = ayah.text,
                                    style = com.anis.app.ui.theme.AnisType.scripture(20),
                                    lineHeight = 38.sp,
                                    color = c.textPrimary,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
            else -> LazyColumn(modifier = Modifier.testTag("quran_surah_list")) {
                items(SurahNames.all(), key = { it.first }) { (number, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            // Each surah on its own surface: without one the index was 114 lines of
                            // text floating on the ground, with nothing to say where a row ended.
                            .background(c.surfaceElevated, MaterialTheme.shapes.large)
                            .clickable { onOpenSurah(number, 1) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .heightIn(min = 40.dp)
                            .testTag("quran_surah_$number"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(c.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) { Text(number.toString(), fontSize = 12.sp, color = c.gold) }
                        Spacer(Modifier.size(12.dp))
                        Text(
                            text = name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                        Text(
                            text = counts.getOrNull(number - 1)?.let { "$it" } ?: "",
                            fontSize = 12.sp,
                            color = c.textSecondary,
                            // Fixed column, so the counts line up instead of hugging the edge.
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 34.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahReader(app: AnisApp, surah: Int, onBack: () -> Unit) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())
    val bookmarks by app.bookmarks().collectAsState(initial = emptySet())
    var ayahs by remember(surah) { mutableStateOf<List<Ayah>>(emptyList()) }
    var loading by remember(surah) { mutableStateOf(true) }
    var failed by remember(surah) { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val reciterName = stringResource(R.string.quran_reciter)

    LaunchedEffect(surah) {
        runCatching { app.quranRepo.surah(surah) }
            .onSuccess { ayahs = it }
            .onFailure { failed = true }
        loading = false
    }

    fun play(from: Int) {
        val tracks = ayahs.map { ayah ->
            Track(
                surahNumber = surah,
                surahName = SurahNames.name(surah) + " · " + ayah.numberInSurah,
                reciterName = reciterName,
                url = QuranRepository.recitationUrl(ayah.number)
            )
        }
        if (tracks.isNotEmpty()) PlayerHolder.play(tracks, from.coerceIn(0, tracks.size - 1))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_reader")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = anisPainter(AnisIcons.Back),
                contentDescription = stringResource(R.string.quran_back),
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("quran_back")
            )
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.quran_surah, SurahNames.name(surah)),
                    style = MaterialTheme.typography.titleLarge,
                    color = c.gold
                )
                Text(
                    text = stringResource(R.string.quran_ayah_count, ayahs.size),
                    fontSize = 11.sp,
                    color = c.textSecondary
                )
            }
        }

        when {
            loading -> Text(stringResource(R.string.quran_loading), color = c.textSecondary, modifier = Modifier.padding(16.dp))
            failed -> Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.quran_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onBack) { Text(stringResource(R.string.quran_back)) }
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize().testTag("quran_ayah_list")
            ) {
                if (surah != 1 && surah != 9) {
                    item {
                        Text(
                            text = stringResource(R.string.quran_basmala),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            textAlign = TextAlign.Center,
                            style = com.anis.app.ui.theme.AnisType.scripture(22),
                            color = c.gold
                        )
                    }
                }
                items(ayahs, key = { it.number }) { ayah ->
                    val bookmarked = bookmarks.contains(ayah.number)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("quran_ayah_${ayah.number}")
                    ) {
                        Text(
                            text = ayah.text,
                            // A list row, not a justified mushaf line: 2.0x line height left a band of
                            // empty space above and below every single-line ayah. 1.55x keeps the
                            // diacritics clear without the gap.
                            style = com.anis.app.ui.theme.AnisType.scripture(23).copy(lineHeight = 36.sp),
                            color = c.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(26.dp).clip(CircleShape).background(c.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) { Text(ayah.numberInSurah.toString(), fontSize = 11.sp, color = c.gold) }
                            Spacer(Modifier.weight(1f))
                            Image(
                                painter = anisPainter(AnisIcons.Play),
                                contentDescription = stringResource(R.string.quran_play_ayah),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        scope.launch { app.settings.setLastRead(surah, ayah.numberInSurah) }
                                        play(ayahs.indexOf(ayah))
                                    }
                                    .testTag("quran_play_${ayah.number}")
                            )
                            Image(
                                painter = anisPainter(if (bookmarked) AnisIcons.HeartSolid else AnisIcons.Heart),
                                contentDescription = stringResource(R.string.quran_bookmark),
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable { scope.launch { app.toggleBookmark(ayah.number, surah) } }
                                    .testTag("quran_bookmark_${ayah.number}")
                            )
                        }
                    }
                }
                // The bottom padding belongs to the list, not to every row: inside the ayah Row it
                // added 132dp to each of them, which is what the empty bands were.
                item { Spacer(Modifier.height(BottomContentPadding)) }
            }
        }
    }
}
