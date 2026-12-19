package com.anis.islamic.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.islamic.AnisApp
import com.anis.islamic.R
import com.anis.islamic.data.PrayerTimes
import com.anis.islamic.ui.components.GlassCard
import com.anis.islamic.ui.components.SectionTitle
import com.anis.islamic.ui.theme.AnisTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun PrayerScreen(app: AnisApp) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    var times by remember { mutableStateOf<PrayerTimes?>(null) }
    var failed by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(Unit) {
        app.prayerApi.today().onSuccess { times = it }.onFailure { failed = true }
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1000)
        }
    }

    val labels = listOf(
        stringResource(R.string.prayer_fajr),
        stringResource(R.string.prayer_sunrise),
        stringResource(R.string.prayer_dhuhr),
        stringResource(R.string.prayer_asr),
        stringResource(R.string.prayer_maghrib),
        stringResource(R.string.prayer_isha)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("prayer_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Text(stringResource(R.string.prayer_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        Text(stringResource(R.string.prayer_city), fontSize = 12.sp, color = c.textSecondary)
        Spacer(Modifier.height(16.dp))

        val current = times
        if (current == null && !failed) {
            Text(stringResource(R.string.prayer_loading), color = c.textSecondary)
        } else if (failed) {
            Column {
                Text(stringResource(R.string.prayer_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = {
                    scope.launch {
                        failed = false
                        app.prayerApi.today().onSuccess { times = it }.onFailure { failed = true }
                    }
                }) { Text(stringResource(R.string.listen_retry)) }
            }
        } else if (current != null) {
            val entries = current.asList()
            val next = entries.map { it.first to parseTime(it.second) }
                .filter { it.second != null && it.second!!.isAfter(now) }
                .minByOrNull { it.second!! }
            val nextName = when (next?.first) {
                "fajr" -> labels[0]; "sunrise" -> labels[1]; "dhuhr" -> labels[2]
                "asr" -> labels[3]; "maghrib" -> labels[4]; "isha" -> labels[5]; else -> labels[0]
            }
            GlassCard(modifier = Modifier.testTag("prayer_hero")) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(c.purpleDeep),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Mosque, contentDescription = null, tint = c.gold) }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.prayer_next), fontSize = 12.sp, color = c.textSecondary)
                    Text(nextName, style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
                    val remaining = next?.second?.let { secondsUntil(it, now) } ?: 0L
                    Text(
                        text = stringResource(R.string.prayer_remaining) + " " + formatRemaining(remaining),
                        fontSize = 13.sp,
                        color = c.gold,
                        modifier = Modifier.testTag("prayer_countdown")
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(stringResource(R.string.prayer_title))
            entries.forEachIndexed { index, (_, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(labels[index], color = c.textPrimary)
                    Text(value, color = c.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun parseTime(value: String): LocalTime? = runCatching {
    LocalTime.parse(value, DateTimeFormatter.ofPattern("HH:mm"))
}.getOrNull()

private fun secondsUntil(target: LocalTime, now: LocalTime): Long {
    val diff = target.toSecondOfDay() - now.toSecondOfDay()
    return if (diff >= 0) diff.toLong() else 0L
}

private fun formatRemaining(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
