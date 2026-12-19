package com.anis.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.core.PrayerMethods
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.core.toClock
import com.anis.app.data.prayer.PlaceResult
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Prayer times for the saved location, calculated on the device. With no location saved the screen
 * offers the two ways to set one: the phone's own fix, or a city search.
 */
@Composable
fun PrayerScreen(app: AnisApp) {
    val c = AnisTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())

    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PlaceResult>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1000)
        }
    }

    val arabic = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "ar"
    val hasLocation = settings.latitude != null && settings.longitude != null
    val times = remember(
        settings.latitude, settings.longitude, settings.method, settings.hanafi, now.toLocalDate()
    ) { app.prayerRepo.forSettings(settings, now.toLocalDate(), now.zone) }
    val next = remember(times, now.toLocalDate()) {
        times.firstOrNull { it.time.isAfter(now) } ?: app.prayerRepo.next(settings, now)
    }

    val detect: () -> Unit = {
        busy = true
        failed = false
        scope.launch {
            val ok = app.locationUseCase.detectAndSave()
            busy = false
            if (!ok) failed = true
        }
    }
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants -> if (grants.values.any { it }) detect() else failed = true }

    val useDeviceLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) detect()
        else permission.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    val runSearch: () -> Unit = {
        if (query.isNotBlank()) {
            searching = true
            scope.launch {
                results = app.locationUseCase.searchPlaces(query.trim())
                searching = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("prayer_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.prayer_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
                Text(
                    text = settings.city ?: stringResource(R.string.prayer_no_city),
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

        if (hasLocation && next != null) {
            GlassCard(modifier = Modifier.testTag("prayer_hero")) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(c.purpleDeep),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Mosque, contentDescription = null, tint = c.gold) }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.prayer_next), fontSize = 12.sp, color = c.textSecondary)
                    Text(
                        text = localizedName(next.prayer) +
                            if (next.time.toLocalDate() != now.toLocalDate()) {
                                " · " + stringResource(R.string.prayer_tomorrow)
                            } else "",
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.textPrimary
                    )
                    Text(
                        text = formatTime(next.time),
                        style = MaterialTheme.typography.titleLarge,
                        color = c.gold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.prayer_remaining) + " " +
                            Duration.between(now, next.time).toClock(),
                        fontSize = 13.sp,
                        color = c.gold,
                        modifier = Modifier.testTag("prayer_countdown")
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(stringResource(R.string.prayer_today))
            times.forEach { entry -> PrayerRow(entry = entry, now = now, next = next) }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.prayer_method, PrayerMethods.label(settings.method, arabic)),
                fontSize = 11.sp,
                color = c.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.prayer_audio_credit),
                fontSize = 10.sp,
                color = c.textSecondary,
                modifier = Modifier.testTag("prayer_audio_credit")
            )
        }

        if (!hasLocation) {
            GlassCard(modifier = Modifier.testTag("prayer_set_location")) {
                Column {
                    Text(stringResource(R.string.prayer_set_location_title), style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.prayer_set_location_body), fontSize = 12.sp, color = c.textSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(c.purpleDeep)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .clickable(onClick = useDeviceLocation)
                                .testTag("prayer_detect"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = if (busy) stringResource(R.string.prayer_locating) else stringResource(R.string.prayer_detect),
                                    fontSize = 13.sp,
                                    color = c.textPrimary
                                )
                            }
                        }
                    }
                    if (failed) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.prayer_location_failed), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            GlassCard {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(stringResource(R.string.prayer_search_hint)) },
                        singleLine = true,
                        trailingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = c.gold)
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runSearch() }),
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
                    if (searching) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.prayer_searching), fontSize = 12.sp, color = c.textSecondary)
                    }
                    if (!searching && results.isEmpty() && query.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.prayer_no_results), fontSize = 12.sp, color = c.textSecondary)
                    }
                    results.forEach { place ->
                        TextButton(
                            onClick = {
                                scope.launch {
                                    app.locationUseCase.saveManual(place)
                                    results = emptyList()
                                    query = ""
                                }
                            },
                            modifier = Modifier.testTag("prayer_place")
                        ) { Text(place.name, color = c.textPrimary) }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PrayerRow(entry: PrayerTimeEntry, now: ZonedDateTime, next: PrayerTimeEntry?) {
    val c = AnisTheme.colors
    val isNext = entry.prayer == next?.prayer && entry.time == next.time
    val passed = !entry.time.isAfter(now)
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
            text = localizedName(entry.prayer),
            color = tint,
            fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(text = formatTime(entry.time), color = tint)
    }
}

@Composable
private fun localizedName(prayer: com.anis.app.core.Prayer): String {
    val ar = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "ar"
    return if (ar) prayer.ar else prayer.en
}

private fun formatTime(time: ZonedDateTime): String =
    time.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
