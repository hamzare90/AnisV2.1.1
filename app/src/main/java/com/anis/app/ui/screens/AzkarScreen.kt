package com.anis.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.core.DhikrCounter
import com.anis.app.data.adhkar.AdhkarCategories
import com.anis.app.data.adhkar.Dhikr
import com.anis.app.ui.components.GlassCard
import com.anis.app.core.toArabicDigits
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * The adhkar with a tap counter that remembers today's progress and starts fresh the next day.
 * The texts come from the bundled asset, so the whole collection reads offline.
 */
@Composable
fun AzkarScreen(app: AnisApp) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val arabic = com.anis.app.core.rememberIsArabic()
    val today = remember { LocalDate.now().toEpochDay() }

    var category by remember { mutableStateOf(AdhkarCategories.all.first().first) }
    var dhikrs by remember { mutableStateOf<List<Dhikr>>(emptyList()) }
    var counts by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    // The saved counts arrive asynchronously; the list waits for them so a late read cannot wipe
    // taps the user has already made.
    var countsLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(category) {
        loading = true
        dhikrs = runCatching { app.adhkarRepo.byCategory(category) }.getOrDefault(emptyList())
        loading = false
    }
    LaunchedEffect(today) {
        counts = app.settings.adhkarCounts(today)
        countsLoaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .padding(horizontal = 16.dp)
            .testTag("azkar_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Text(stringResource(R.string.azkar_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        Text(
            text = stringResource(R.string.azkar_offline_note),
            fontSize = 11.sp,
            color = c.textSecondary
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdhkarCategories.all.forEach { (key, ar, en) ->
                val selected = key == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) c.purpleDeep else c.surfaceElevated)
                        .clickable { category = key }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("azkar_category_$key"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (arabic) ar else en,
                        fontSize = 13.sp,
                        color = if (selected) c.gold else c.textSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (loading || !countsLoaded) {
            Text(stringResource(R.string.azkar_loading), color = c.textSecondary)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().testTag("azkar_list")) {
                items(dhikrs, key = { it.id }) { dhikr ->
                    val count = counts[dhikr.id] ?: 0
                    val done = DhikrCounter.isComplete(count, dhikr.count)
                    GlassCard(
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .clickable(enabled = !done) {
                                val next = DhikrCounter.next(count, dhikr.count)
                                counts = counts + (dhikr.id to next)
                                scope.launch { app.settings.setAdhkarCount(today, dhikr.id, next) }
                            }
                            .testTag("azkar_card_${dhikr.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = dhikr.text,
                                // Adhkar are hadith and dhikr, not mushaf text: Amiri at 19sp keeps them
                                // compact, where Amiri Quran's marks and wide spacing run loose.
                                style = com.anis.app.ui.theme.AnisType.quote(19),
                                lineHeight = 36.sp,
                                color = c.textPrimary
                            )
                            if (dhikr.source.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                // The reference numbers live in the JSON as Latin digits; in Arabic
                                // they read as part of the sentence, so they follow the same rule.
                                Text(
                                    if (arabic) dhikr.source.toArabicDigits() else dhikr.source,
                                    fontSize = 11.sp,
                                    color = c.gold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { DhikrCounter.progress(count, dhikr.count) },
                                    modifier = Modifier.weight(1f).height(6.dp),
                                    color = c.gold,
                                    trackColor = c.hairline
                                )
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    text = if (arabic) "${count.toArabicDigits()} / ${dhikr.count.toArabicDigits()}"
                                    else "$count / ${dhikr.count}",
                                    fontSize = 12.sp,
                                    color = if (done) c.gold else c.textSecondary,
                                    // Left to right, or "0 / 3" reads as "3 / 0" in Arabic.
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                                    ),
                                    modifier = Modifier.testTag("azkar_count_${dhikr.id}")
                                )
                                if (done) {
                                    Spacer(Modifier.size(6.dp))
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = stringResource(R.string.azkar_done),
                                        tint = c.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.size(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(c.surfaceElevated)
                                        .clickable {
                                            counts = counts + (dhikr.id to 0)
                                            scope.launch { app.settings.setAdhkarCount(today, dhikr.id, 0) }
                                        }
                                        .testTag("azkar_reset_${dhikr.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.azkar_reset),
                                        tint = c.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
