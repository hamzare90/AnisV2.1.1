package com.anis.app.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.core.toArabicDigits
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch

/**
 * The tasbih. One big target, a running total that survives leaving the screen, and a cycle that
 * counts up to 33 or 99 and starts again, which is how the dhikr after the prayer is counted.
 */
@Composable
fun TasbihScreen(app: AnisApp, onBack: () -> Unit) {
    val c = AnisTheme.colors
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())
    var cycle by remember { mutableStateOf(33) }
    var inCycle by remember { mutableStateOf(0) }
    val total = settings.tasbihCount
    val arabic = LocalConfiguration.current.locales[0].language == "ar"

    /**
     * One rule for Arabic screens: a count, a total or a date is written in Arabic-Indic digits.
     * Clock times stay Latin, because Cairo draws the Arabic zero as a dot inside a time.
     */
    fun digits(value: Int): String = if (arabic) value.toArabicDigits() else value.toString()

    fun tick() {
        inCycle = (inCycle + 1) % cycle
        val next = total + 1
        scope.launch { app.settings.setTasbih(next) }
        val vibrator = ctx.getSystemService(Vibrator::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
            .padding(horizontal = 16.dp)
            .testTag("tasbih_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.quran_back),
                tint = c.gold,
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("tasbih_back")
            )
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.tasbih_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.tasbih_subtitle), fontSize = 12.sp, color = c.textSecondary)
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(33, 99).forEach { target ->
                val selected = cycle == target
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) c.purpleDeep else c.surfaceElevated)
                        .clickable { cycle = target; inCycle = 0 }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("tasbih_cycle_$target"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = digits(target),
                        fontSize = 13.sp,
                        color = if (selected) c.gold else c.textSecondary
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(c.surfaceElevated)
                    .clickable {
                        inCycle = 0
                        scope.launch { app.settings.setTasbih(0) }
                    }
                    .testTag("tasbih_reset"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.tasbih_reset), tint = c.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(c.purpleDeep, c.surface)))
                .clickable { tick() }
                .testTag("tasbih_target"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = digits(inCycle),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.gold,
                    modifier = Modifier.testTag("tasbih_cycle_count")
                )
                Text(
                    text = stringResource(R.string.tasbih_of, digits(cycle)),
                    fontSize = 13.sp,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.tasbih_total, digits(total)),
                    fontSize = 13.sp,
                    color = c.textPrimary,
                    modifier = Modifier.testTag("tasbih_total")
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.tasbih_hint), fontSize = 11.sp, color = c.textSecondary)
    }
}
