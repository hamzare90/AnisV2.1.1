package com.anis.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.alarm.ExactAlarm
import com.anis.app.core.Prayer
import com.anis.app.core.PrayerMethods
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.core.toArabicDigits
import com.anis.app.core.toClock
import com.anis.app.data.prayer.PlaceResult
import com.anis.app.data.prayer.PrayerTimes
import com.anis.app.ui.components.BottomContentPadding
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.prayer.PrayerUiState
import com.anis.app.ui.prayer.PrayerViewModel
import com.anis.app.ui.theme.AnisTheme
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcon
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

/**
 * Prayer times for the saved location, calculated on the device. With no location saved the screen
 * offers the two ways to set one, and with one saved the same card changes it: the location is never
 * locked away behind a first-run step.
 */
@Composable
fun PrayerRoute(app: AnisApp) {
    val vm: PrayerViewModel = viewModel(factory = PrayerViewModel.factory(app))
    val state by vm.state.collectAsStateWithLifecycle()
    // The prayer log is per local day, in the zone the times were computed for.
    val day = remember(state.times.now) {
        (state.times.now ?: java.time.ZonedDateTime.now()).toLocalDate().toString()
    }
    val logged by app.loggedPrayers(day).collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    PrayerScreen(
        state = state,
        logged = logged,
        onToggleLogged = { prayer ->
            scope.launch { app.setPrayerLogged(day, prayer.key, prayer.key !in logged) }
        },
        onMethod = vm::setMethod,
        onShiftOffset = vm::shiftOffset,
        onResetOffset = { prayer -> vm.setOffset(prayer, 0) },
        onQueryChange = vm::onQueryChange,
        onSearch = vm::search,
        onSavePlace = vm::savePlace,
        onDetect = vm::detectLocation,
        onRefreshAlarm = vm::refreshExactAlarm
    )
}

@Composable
fun PrayerScreen(
    state: PrayerUiState,
    logged: Set<String> = emptySet(),
    onToggleLogged: (Prayer) -> Unit = {},
    onMethod: (String) -> Unit,
    onShiftOffset: (Prayer, Int) -> Unit,
    onResetOffset: (Prayer) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSavePlace: (PlaceResult) -> Unit,
    onDetect: () -> Unit,
    onRefreshAlarm: () -> Unit
) {
    val c = AnisTheme.colors
    val ctx = LocalContext.current
    val arabic = com.anis.app.core.rememberIsArabic()
    val times = state.times
    var editingLocation by remember { mutableStateOf(false) }

    // The system screen for the exact-alarm grant; the state is re-read when it comes back, so the
    // card disappears the moment the grant lands instead of waiting for a restart.
    val alarmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { onRefreshAlarm() }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants -> if (grants.values.any { it }) onDetect() }

    val useDeviceLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) onDetect()
        else permission.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("prayer_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.prayer_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
                Text(
                    text = times.city ?: stringResource(R.string.prayer_no_city),
                    fontSize = 12.sp,
                    color = c.textSecondary,
                    modifier = Modifier.testTag("prayer_city")
                )
            }
            Text(
                text = stringResource(R.string.prayer_offline_note),
                fontSize = 10.sp,
                color = c.textSecondary
            )
        }
        Spacer(Modifier.height(16.dp))

        if (state.loading) {
            Text(stringResource(R.string.prayer_loading), fontSize = 12.sp, color = c.textSecondary)
        } else {
            if (times.hasLocation && times.next != null) {
                NextPrayerCard(times)
                Spacer(Modifier.height(12.dp))
            }

            // Above the times on purpose: an alarm that fires a few minutes late is a problem he has
            // to be able to fix from the screen he is already looking at.
            if (!state.exactAlarmAllowed) {
                AlarmCard(onGrant = { alarmLauncher.launch(ExactAlarm.requestIntent(ctx)) })
                Spacer(Modifier.height(12.dp))
            }

            if (times.hasLocation && times.next != null) {
                SectionTitle(stringResource(R.string.prayer_today))
                times.entries.forEach { entry ->
                    PrayerRow(
                        entry = entry,
                        next = times.next,
                        now = times.now,
                        logged = entry.prayer.key in logged,
                        onToggleLogged = { onToggleLogged(entry.prayer) }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.prayer_method, PrayerMethods.label(times.method, arabic)),
                    fontSize = 11.sp,
                    color = c.textSecondary,
                    modifier = Modifier.testTag("prayer_method_label")
                )
                Spacer(Modifier.height(16.dp))
            }

            LocationCard(
                times = times,
                state = state,
                editing = editingLocation || !times.hasLocation,
                onToggleEdit = { editingLocation = !editingLocation },
                onDetect = useDeviceLocation,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onSavePlace = onSavePlace
            )
            Spacer(Modifier.height(16.dp))

            MethodSection(method = times.method, arabic = arabic, onMethod = onMethod)
            Spacer(Modifier.height(16.dp))

            OffsetSection(times = times, arabic = arabic, onShift = onShiftOffset, onReset = onResetOffset)
        }
        Spacer(Modifier.height(BottomContentPadding))
    }
}

@Composable
private fun NextPrayerCard(times: PrayerTimes) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    val next = times.next ?: return
    GlassCard(modifier = Modifier.testTag("prayer_hero")) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(c.purpleDeep),
                contentAlignment = Alignment.Center
            ) { Image(anisPainter(AnisIcons.Prayer), contentDescription = null) }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.prayer_next), fontSize = 12.sp, color = c.textSecondary)
            Text(
                text = prayerName(next.prayer, arabic) +
                    if (times.nextIsTomorrow) " · " + stringResource(R.string.prayer_tomorrow) else "",
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary
            )
            Text(
                text = formatTime(next),
                style = MaterialTheme.typography.titleLarge,
                color = c.gold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.prayer_remaining) + " " + times.remaining.toClock(),
                fontSize = 13.sp,
                color = c.gold,
                modifier = Modifier.testTag("prayer_countdown")
            )
        }
    }
}

/**
 * The exact-alarm grant. Without it the adhan still rings, but Android may fire it a few minutes off,
 * so the card explains that rather than just asking for a permission.
 */
@Composable
private fun AlarmCard(onGrant: () -> Unit) {
    val c = AnisTheme.colors
    GlassCard(modifier = Modifier.testTag("prayer_alarm_card")) {
        Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(c.purpleDeep),
                contentAlignment = Alignment.Center
            ) { Image(anisPainter(AnisIcons.Alarm), contentDescription = null, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.prayer_alarm_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
                Text(
                    stringResource(R.string.prayer_alarm_body),
                    fontSize = 12.sp,
                    color = c.textSecondary
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.gold)
                .clickable(onClick = onGrant)
                .padding(vertical = 13.dp)
                .testTag("prayer_alarm_grant"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.prayer_alarm_grant),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.background
            )
        }
        }
    }
}

@Composable
private fun LocationCard(
    times: PrayerTimes,
    state: PrayerUiState,
    editing: Boolean,
    onToggleEdit: () -> Unit,
    onDetect: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSavePlace: (PlaceResult) -> Unit
) {
    val c = AnisTheme.colors
    GlassCard(modifier = Modifier.testTag("prayer_set_location")) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (times.hasLocation) stringResource(R.string.prayer_location_title)
                        else stringResource(R.string.prayer_set_location_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        text = times.city ?: stringResource(R.string.prayer_set_location_body),
                        fontSize = 12.sp,
                        color = c.textSecondary,
                        modifier = Modifier.testTag("prayer_location_value")
                    )
                }
                if (times.hasLocation) {
                    TextButton(onClick = onToggleEdit, modifier = Modifier.testTag("prayer_change_location")) {
                        Text(
                            stringResource(if (editing) R.string.prayer_location_close else R.string.prayer_change_location),
                            color = c.gold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            if (editing) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.purpleDeep)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .clickable(onClick = onDetect)
                            .testTag("prayer_detect"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(anisPainter(AnisIcons.Location), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = if (state.locating) stringResource(R.string.prayer_locating)
                                else stringResource(R.string.prayer_detect),
                                fontSize = 13.sp,
                                color = c.textPrimary
                            )
                        }
                    }
                }
                if (state.locationFailed) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.prayer_location_failed),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("prayer_location_failed")
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = { Text(stringResource(R.string.prayer_search_hint)) },
                    singleLine = true,
                    trailingIcon = {
                        Image(
                            anisPainter(AnisIcons.Search),
                            contentDescription = null,
                            modifier = Modifier.clickable(onClick = onSearch).testTag("prayer_search_button")
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = c.gold,
                        unfocusedBorderColor = c.surfaceElevated,
                        focusedTextColor = c.textPrimary,
                        unfocusedTextColor = c.textPrimary,
                        focusedLabelColor = c.gold,
                        unfocusedLabelColor = c.textSecondary,
                        cursorColor = c.gold
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("prayer_search_field")
                )
                if (state.searching) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.prayer_searching), fontSize = 12.sp, color = c.textSecondary)
                }
                if (!state.searching && state.results.isEmpty() && state.query.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.prayer_no_results), fontSize = 12.sp, color = c.textSecondary)
                }
                state.results.forEach { place ->
                    TextButton(
                        onClick = { onSavePlace(place) },
                        modifier = Modifier.testTag("prayer_place")
                    ) { Text(place.name, color = c.textPrimary) }
                }
            }
        }
    }
}

/** The method, as chips: the estimate first, because that is what a Moroccan user wants by default. */
@Composable
private fun MethodSection(method: String, arabic: Boolean, onMethod: (String) -> Unit) {
    val c = AnisTheme.colors
    SectionTitle(stringResource(R.string.prayer_method_title))
    val chipScroll = rememberScrollState()
    val strip = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(strip)
            .background(c.surface)
            .border(1.dp, c.glassBorder, strip)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(chipScroll)
                .padding(vertical = 8.dp)
                .testTag("prayer_methods"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.width(10.dp))
            PrayerMethods.keys.forEach { key ->
                val chosen = key == method
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        // The unselected chip is a surface with a hairline, not the elevated tone: on
                        // the light theme that tone is within a hair of the page and the chip vanishes.
                        .background(if (chosen) c.purpleDeep else c.surface)
                        .border(
                            width = 1.dp,
                            color = if (chosen) c.gold else c.glassBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onMethod(key) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("prayer_method_chip_$key"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = PrayerMethods.label(key, arabic),
                        fontSize = 12.sp,
                        color = if (chosen) c.gold else c.textSecondary,
                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
        }
        // The row scrolls sideways and twelve methods do not fit: an edge fade says so without a
        // scrollbar. It fades into the strip's own surface, so it matches in both themes, and it has no
        // pointer input, so it never eats a tap on the chip under it.
        // Each fade appears only when there is something hidden on that side, so the selected chip at
        // the start is never dimmed by an overlay that has nothing to hide.
        val fade = androidx.compose.ui.graphics.Color.Transparent
        if (chipScroll.canScrollBackward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(34.dp)
                    .background(Brush.horizontalGradient(listOf(c.surface, fade)))
            )
        }
        if (chipScroll.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(34.dp)
                    .background(Brush.horizontalGradient(listOf(fade, c.surface)))
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.prayer_estimate_note),
        fontSize = 11.sp,
        color = c.textSecondary,
        modifier = Modifier.padding(horizontal = 4.dp).testTag("prayer_estimate_note")
    )
}

/**
 * Per-prayer offsets in minutes. This is how the estimate becomes his own timetable: he compares a
 * prayer with his local mosque and moves it by a minute or two, and the alarms follow.
 */
@Composable
private fun OffsetSection(
    times: PrayerTimes,
    arabic: Boolean,
    onShift: (Prayer, Int) -> Unit,
    onReset: (Prayer) -> Unit
) {
    val c = AnisTheme.colors
    SectionTitle(stringResource(R.string.prayer_offsets_title))
    GlassCard(modifier = Modifier.testTag("prayer_offsets")) {
        Column {
            Prayer.withAdhan.forEach { prayer ->
                val minutes = times.offsets[prayer.key] ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("prayer_offset_row_${prayer.key}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        prayerName(prayer, arabic),
                        color = if (minutes == 0) c.textPrimary else c.gold,
                        modifier = Modifier.weight(1f)
                    )
                    StepButton(
                        icon = AnisIcons.Minus,
                        tag = "prayer_offset_minus_${prayer.key}",
                        onClick = { onShift(prayer, -1) }
                    )
                    Text(
                        text = offsetLabel(minutes, arabic),
                        fontSize = 13.sp,
                        color = if (minutes == 0) c.textSecondary else c.gold,
                        modifier = Modifier
                            .width(52.dp)
                            .testTag("prayer_offset_value_${prayer.key}"),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    StepButton(
                        icon = AnisIcons.Plus,
                        tag = "prayer_offset_plus_${prayer.key}",
                        onClick = { onShift(prayer, 1) }
                    )
                    if (minutes != 0) {
                        TextButton(
                            onClick = { onReset(prayer) },
                            modifier = Modifier.testTag("prayer_offset_reset_${prayer.key}")
                        ) { Text(stringResource(R.string.prayer_offset_reset), color = c.textSecondary, fontSize = 11.sp) }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.prayer_offsets_note),
                fontSize = 11.sp,
                color = c.textSecondary
            )
        }
    }
}

@Composable
private fun StepButton(icon: AnisIcon, tag: String, onClick: () -> Unit) {
    val c = AnisTheme.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(c.surfaceElevated)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) { Image(anisPainter(icon), contentDescription = null, modifier = Modifier.size(16.dp)) }
}

/** "+3 د" in Arabic, "+3 min" in English; zero shows as a bare zero so an untouched row reads clean. */
private fun offsetLabel(minutes: Int, arabic: Boolean): String {
    // An explicit Latin zero: the Arabic-Indic zero is a single dot, and a dash next to a minus button
    // reads as a second minus sign.
    if (minutes == 0) return "0"
    val digits = if (arabic) kotlin.math.abs(minutes).toString().toArabicDigits()
    else kotlin.math.abs(minutes).toString()
    val unit = if (arabic) "د" else "min"
    return (if (minutes > 0) "+$digits" else "−$digits") + " " + unit
}

@Composable
private fun PrayerRow(
    entry: PrayerTimeEntry,
    next: PrayerTimeEntry?,
    now: ZonedDateTime?,
    logged: Boolean = false,
    onToggleLogged: (() -> Unit)? = null
) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    val isNext = next != null && entry.prayer == next.prayer && entry.time == next.time
    // Read from the state's instant, not the wall clock: the row must agree with the countdown above it.
    val passed = now != null && !entry.time.isAfter(now)
    val tint = when {
        isNext -> c.gold
        passed -> c.textSecondary
        else -> c.textPrimary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isNext) c.surfaceElevated else c.surface.copy(alpha = 0f))
            .height(46.dp)
            .padding(horizontal = if (isNext) 12.dp else 0.dp)
            .testTag("prayer_row_${entry.prayer.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = prayerName(entry.prayer, arabic),
            color = tint,
            fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            // A small target of its own rather than a clickable row: making the row clickable merges
            // its semantics and hides the time from anything reading the merged tree.
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(enabled = onToggleLogged != null) { onToggleLogged?.invoke() }
                    .testTag("prayer_log_${entry.prayer.key}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (logged) "✓" else "○",
                    color = if (logged) c.gold else c.textSecondary,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.size(6.dp))
            Text(
                text = formatTime(entry),
                color = tint,
                modifier = Modifier.testTag("prayer_time_${entry.prayer.key}")
            )
        }
    }
}

private fun prayerName(prayer: Prayer, arabic: Boolean): String = if (arabic) prayer.ar else prayer.en

private fun formatTime(time: PrayerTimeEntry): String =
    time.time.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
