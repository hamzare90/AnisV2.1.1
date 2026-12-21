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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AppScreen
import com.anis.app.R
import com.anis.app.ui.components.GlassCard
import com.anis.app.ui.components.SectionTitle
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.theme.AnisTheme

/**
 * The fourth destination. Everything that used to be a bar slot of its own is a row here, grouped by
 * what it is for, so the bar stays at four and the app can keep growing without crowding it.
 */
@Composable
fun MoreScreen(onOpen: (AppScreen) -> Unit) {
    val c = AnisTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("more_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Text(
            stringResource(R.string.more_title),
            style = MaterialTheme.typography.headlineMedium,
            color = c.gold
        )
        Spacer(Modifier.height(8.dp))

        SectionTitle(stringResource(R.string.more_worship))
        MoreRow(AppScreen.PRAYER, AnisIcons.Prayer, R.string.more_prayer, R.string.more_prayer_sub, onOpen)
        MoreRow(AppScreen.TASBIH, AnisIcons.Tasbih, R.string.tasbih_title, R.string.more_tasbih_sub, onOpen)
        MoreRow(AppScreen.QIBLA, AnisIcons.Qibla, R.string.qibla_title, R.string.more_qibla_sub, onOpen)
        MoreRow(AppScreen.HIJRI, AnisIcons.Calendar, R.string.hijri_title, R.string.more_hijri_sub, onOpen)

        Spacer(Modifier.height(8.dp))
        SectionTitle(stringResource(R.string.more_audio))
        MoreRow(AppScreen.LISTENING, AnisIcons.Headphones, R.string.nav_listen, R.string.more_listen_sub, onOpen)
        MoreRow(AppScreen.LIBRARY, AnisIcons.Heart, R.string.library_title, R.string.more_library_sub, onOpen)

        Spacer(Modifier.height(8.dp))
        SectionTitle(stringResource(R.string.more_app))
        MoreRow(AppScreen.SETTINGS, AnisIcons.Settings, R.string.settings_title, R.string.more_settings_sub, onOpen)

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MoreRow(
    screen: AppScreen,
    @androidx.annotation.DrawableRes icon: Int,
    title: Int,
    subtitle: Int,
    onOpen: (AppScreen) -> Unit
) {
    val c = AnisTheme.colors
    GlassCard(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clickable { onOpen(screen) }
            .testTag("more_${screen.key}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(c.purpleDeep),
                contentAlignment = Alignment.Center
            ) { Icon(painterResource(icon), contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Text(stringResource(subtitle), fontSize = 11.sp, color = c.textSecondary, maxLines = 1)
            }
        }
    }
}
