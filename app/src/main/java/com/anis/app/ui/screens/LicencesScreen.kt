package com.anis.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.R
import com.anis.app.core.LicenceEntry
import com.anis.app.core.Licences
import com.anis.app.core.rememberIsArabic
import com.anis.app.ui.theme.AnisTheme

/**
 * One row per source: what it is, the licence it is used under, and a tap that opens the licence or the
 * project page. No personal names anywhere on this screen; the licence texts themselves live in
 * assets/licenses because the law requires them to travel with the material.
 */
@Composable
fun LicencesScreen(onBack: () -> Unit) {
    val c = AnisTheme.colors
    val arabic = rememberIsArabic()
    val context = LocalContext.current
    val entries = Licences.rows(arabic)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .testTag("licences_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.quran_back),
                tint = c.gold,
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("licences_back")
            )
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.licences_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.licences_intro),
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary
        )
        Spacer(Modifier.height(18.dp))

        entries.forEach { (entry, name) ->
            LicenceRow(entry, name, arabic) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(entry.url)))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun LicenceRow(entry: LicenceEntry, name: String, arabic: Boolean, onOpen: () -> Unit) {
    val c = AnisTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceElevated, MaterialTheme.shapes.large)
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("licence_${entry.url.substringAfter("://").substringBefore("/").replace('.', '_')}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(
                text = entry.licence + (entry.note(arabic)?.let { " · $it" } ?: ""),
                fontSize = 12.sp,
                color = c.textSecondary
            )
        }
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = c.gold,
            modifier = Modifier.size(18.dp)
        )
    }
}
