package com.anis.islamic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.islamic.R
import com.anis.islamic.data.AzkarData
import com.anis.islamic.ui.components.GlassCard
import com.anis.islamic.ui.components.SectionTitle
import com.anis.islamic.ui.theme.AnisTheme

@Composable
fun AzkarScreen() {
    val c = AnisTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("azkar_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Text(stringResource(R.string.azkar_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        Spacer(Modifier.height(12.dp))

        SectionTitle(stringResource(R.string.azkar_morning))
        AzkarData.morning.forEach { zikr ->
            GlassCard(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(zikr, fontSize = 16.sp, lineHeight = 30.sp, color = c.textPrimary)
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionTitle(stringResource(R.string.azkar_evening))
        AzkarData.evening.forEach { zikr ->
            GlassCard(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(zikr, fontSize = 16.sp, lineHeight = 30.sp, color = c.textPrimary)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
