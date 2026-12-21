package com.anis.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.ui.theme.AnisTheme

/**
 * The card every screen builds on. One radius, one padding, one hairline, and a fill that lifts very
 * slightly off the ground toward its top edge, so a stack of cards reads as a stack rather than as
 * boxes drawn on a background.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val c = AnisTheme.colors
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.glassFill, c.surface)))
            .border(1.dp, c.glassBorder, shape)
            .padding(18.dp)
    ) { content() }
}

/**
 * A section label with the small gold rule that gives the long scrolling screens their rhythm. It sits
 * at the start of the line, so it mirrors in Arabic without a second layout.
 */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    val c = AnisTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(13.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.gold)
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            letterSpacing = 0.7.sp,
            fontWeight = FontWeight.Medium,
            color = c.textSecondary
        )
    }
}

@Composable
fun RowSpace(items: List<Pair<String, String>>) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        items.forEach { (label, value) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, fontSize = 12.sp, color = AnisTheme.colors.textSecondary)
                Text(value, fontSize = 15.sp, color = AnisTheme.colors.textPrimary)
            }
        }
    }
}
