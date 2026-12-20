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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.core.Prayer
import com.anis.app.core.PrayerMethods
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch

/** Everything the user can change, in one place, including the credits. */
@Composable
fun SettingsScreen(
    app: AnisApp,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
    onOpenLicences: () -> Unit = {}
) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val arabic = com.anis.app.core.rememberIsArabic()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("settings_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.quran_back),
                tint = c.gold,
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("settings_back")
            )
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.settings_location))
        GlassCard {
            Column {
                Text(settings.city ?: stringResource(R.string.prayer_no_city), color = c.textPrimary)
                Text(
                    text = if (settings.latitude != null) {
                        String.format(java.util.Locale.ROOT, "%.4f, %.4f", settings.latitude, settings.longitude)
                    } else {
                        stringResource(R.string.settings_location_hint)
                    },
                    fontSize = 11.sp,
                    color = c.textSecondary,
                    style = androidx.compose.ui.text.TextStyle(
                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                    )
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.settings_method))
        PrayerMethods.keys.forEach { key ->
            val selected = settings.method == key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { scope.launch { app.settings.setMethod(key) } }
                    .padding(vertical = 10.dp, horizontal = 8.dp)
                    .testTag("settings_method_$key"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PrayerMethods.label(key, arabic),
                    color = if (selected) c.gold else c.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.settings_madhab))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false to R.string.settings_madhab_shafi, true to R.string.settings_madhab_hanafi).forEach { (hanafi, label) ->
                val selected = settings.hanafi == hanafi
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) c.purpleDeep else c.surfaceElevated)
                        .clickable { scope.launch { app.settings.setHanafi(hanafi) } }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag(if (hanafi) "settings_madhab_hanafi" else "settings_madhab_shafi"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(label), fontSize = 13.sp, color = if (selected) c.gold else c.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.settings_adhan))
        Prayer.withAdhan.forEach { prayer ->
            val on = prayer.key in settings.adhanPrayers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val next = if (on) settings.adhanPrayers - prayer.key else settings.adhanPrayers + prayer.key
                        scope.launch { app.settings.setAdhanPrayers(next) }
                    }
                    .padding(vertical = 10.dp, horizontal = 8.dp)
                    .testTag("settings_adhan_${prayer.key}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (arabic) prayer.ar else prayer.en,
                    color = if (on) c.gold else c.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (on) c.purpleDeep else c.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (on) Icon(Icons.Rounded.Check, contentDescription = null, tint = c.gold, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(stringResource(R.string.settings_appearance))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleTheme)
                .padding(vertical = 12.dp, horizontal = 8.dp)
                .testTag("settings_theme"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (dark) stringResource(R.string.settings_theme_dark) else stringResource(R.string.settings_theme_light),
                color = c.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(stringResource(R.string.settings_theme_switch), fontSize = 12.sp, color = c.gold)
        }
        Spacer(Modifier.height(20.dp))

        SectionTitle(stringResource(R.string.settings_credits))
        GlassCard(modifier = Modifier.testTag("settings_licences").clickable { onOpenLicences() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.settings_open_licences),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.gold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = c.gold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        GlassCard {
            Column {
                Text(stringResource(R.string.prayer_audio_credit), fontSize = 12.sp, color = c.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_credit_fonts), fontSize = 12.sp, color = c.textSecondary)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_credit_quran), fontSize = 12.sp, color = c.textSecondary)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_credit_recitations), fontSize = 12.sp, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
