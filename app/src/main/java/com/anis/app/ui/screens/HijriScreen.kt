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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.ui.components.BottomContentPadding
import com.anis.app.core.Hijri
import com.anis.app.core.toArabicDigits
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.theme.AnisTheme
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

/**
 * The Hijri month as a page: a grid of the month's days with today marked, the Gregorian date under
 * the month name, arrows to step through the months, and the day offset the user can nudge when their
 * local sighting differs by a day.
 */
@Composable
fun HijriScreen(app: AnisApp, onBack: () -> Unit) {
    val c = AnisTheme.colors
    val scope = rememberCoroutineScope()
    val arabic = com.anis.app.core.rememberIsArabic()
    val settings by app.settings.settings.collectAsState(initial = UserSettings())
    val today = remember { LocalDate.now() }
    var monthShift by remember { mutableStateOf(0L) }

    val anchor = remember(monthShift, settings.hijriOffset) {
        HijrahDate.from(today.plusDays(settings.hijriOffset.toLong())).plus(monthShift, java.time.temporal.ChronoUnit.MONTHS)
    }
    val monthLength = anchor.lengthOfMonth()
    val firstDay = anchor.with(ChronoField.DAY_OF_MONTH, 1)
    // Sunday-first, matching the header row: java.time counts Monday as 1 and Sunday as 7, so a
    // plain minus-one would shift every day one column to the left of its weekday.
    val leading = Hijri.column(Hijri.weekdayOf(firstDay))
    val todayHijri = Hijri.of(today, settings.hijriOffset)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("hijri_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = anisPainter(AnisIcons.Back),
                contentDescription = stringResource(R.string.quran_back),
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("hijri_back")
            )
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.hijri_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { monthShift -= 1 }, modifier = Modifier.testTag("hijri_prev")) {
                Text("‹", fontSize = 24.sp, color = c.gold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = (if (arabic) Hijri.monthsAr else Hijri.monthsEn)[anchor.get(ChronoField.MONTH_OF_YEAR) - 1] +
                        " " + (if (arabic) anchor.get(ChronoField.YEAR).toArabicDigits() else anchor.get(ChronoField.YEAR).toString()),
                    style = MaterialTheme.typography.titleLarge,
                    color = c.textPrimary,
                    modifier = Modifier.testTag("hijri_month")
                )
                Text(
                    text = if (arabic) Hijri.gregorianAr(today) else Hijri.gregorianEn(today),
                    fontSize = 12.sp,
                    // textSecondary was too close to the ground to read at this size in dark mode.
                    color = c.textPrimary.copy(alpha = 0.78f),
                    modifier = Modifier.testTag("hijri_gregorian")
                )
            }
            TextButton(onClick = { monthShift += 1 }, modifier = Modifier.testTag("hijri_next")) {
                Text("›", fontSize = 24.sp, color = c.gold)
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (if (arabic) Hijri.weekdayAr else Hijri.weekdayEn).forEachIndexed { i, label ->
                Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        fontSize = 11.sp,
                        color = c.textSecondary,
                        modifier = Modifier.testTag("hijri_head_$i")
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        val cells = leading + monthLength
        var day = 1
        for (row in 0 until ((cells + 6) / 7)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    if (index < leading || day > monthLength) {
                        Spacer(Modifier.size(40.dp))
                    } else {
                        val thisDay = day
                        val isToday = monthShift == 0L && thisDay == todayHijri.day
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                // Every day gets a surface, not only today: over the patterned ground a
                                // bare number reads as noise rather than as a cell of a grid.
                                .background(
                                    when {
                                        // Today is the strongest cell in both themes: the deep gold
                                        // accent in light mode, the purple disc in dark.
                                        isToday && !c.isDark -> c.gold
                                        isToday -> c.purpleDeep
                                        else -> c.surface.copy(alpha = if (c.isDark) 0.60f else 0.92f)
                                    }
                                )
                                .testTag("hijri_day_$thisDay"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (arabic) thisDay.toArabicDigits() else "$thisDay",
                                fontSize = 13.sp,
                                color = when {
                                    isToday && !c.isDark -> c.background
                                    isToday -> c.gold
                                    else -> c.textPrimary
                                },
                                fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                        day++
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.hijri_offset), fontSize = 12.sp, color = c.textSecondary)
            Spacer(Modifier.size(10.dp))
            listOf(-1, 0, 1).forEach { delta ->
                val selected = settings.hijriOffset == delta
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.purpleDeep else c.surfaceElevated)
                        .clickable { scope.launch { app.settings.setHijriOffset(delta) } }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("hijri_offset_$delta"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (delta > 0) "+1" else if (delta < 0) "-1" else "0",
                        fontSize = 12.sp,
                        color = if (selected) c.gold else c.textSecondary
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (arabic) Hijri.formatAr(today, settings.hijriOffset)
            else Hijri.formatEn(today, settings.hijriOffset),
            fontSize = 12.sp,
            color = c.gold,
            modifier = Modifier.testTag("hijri_today_line")
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (arabic) Hijri.formatEn(today, settings.hijriOffset)
            else Hijri.formatAr(today, settings.hijriOffset),
            fontSize = 11.sp,
            color = c.textSecondary,
            // The Latin line keeps Latin order inside an Arabic screen: without this the bidi
            // algorithm pushes the day number to the end and it reads "Rajab 1448 AH 10".
            style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
        )
        Spacer(Modifier.height(BottomContentPadding))
    }
}
