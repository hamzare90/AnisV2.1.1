package com.anis.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.R
import com.anis.app.ui.icons.AnisIcon
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter
import com.anis.app.ui.theme.AnisTheme

/**
 * The four destinations of the app shell: Home, Quran, Adhkar, More. Everything that is not one of
 * those four lives inside More, so the bar never grows a fifth slot as the app gains screens.
 */
enum class AnisTab(val tag: String) {
    HOME("nav_home"),
    QURAN("nav_quran"),
    ADHKAR("nav_azkar"),
    MORE("nav_more")
}

/**
 * Floating bar with four slots. The order is written start-to-end so RTL mirrors it automatically.
 * The selected slot is the only place the filled icon variant is used, so the current destination is
 * legible without relying on colour.
 */
@Composable
fun AnisBottomBar(selected: AnisTab, onSelect: (AnisTab) -> Unit, modifier: Modifier = Modifier) {
    val c = AnisTheme.colors
    val shape = RoundedCornerShape(26.dp)
    val compact = LocalConfiguration.current.screenHeightDp < 640 ||
        LocalConfiguration.current.screenWidthDp < 360
    val barHeight = if (compact) 62.dp else 74.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (compact) 10.dp else 16.dp)
            .height(barHeight)
            .clip(shape)
            // Glass, not a slab: translucent enough that the ground and its motif read through the bar.
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color.White.copy(alpha = if (c.isDark) 0.09f else 0.40f),
                        c.glassFill.copy(alpha = if (c.isDark) 0.62f else 0.78f)
                    )
                )
            )
            .border(1.dp, c.glassBorder, shape)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavSlot(AnisTab.HOME, AnisIcons.Home, AnisIcons.HomeSolid, R.string.nav_home, selected, onSelect, compact)
        NavSlot(AnisTab.QURAN, AnisIcons.Quran, AnisIcons.QuranSolid, R.string.nav_quran, selected, onSelect, compact)
        NavSlot(AnisTab.ADHKAR, AnisIcons.Adhkar, AnisIcons.AdhkarSolid, R.string.nav_azkar, selected, onSelect, compact)
        NavSlot(AnisTab.MORE, AnisIcons.More, AnisIcons.MoreSolid, R.string.nav_more, selected, onSelect, compact)
    }
}

@Composable
private fun NavSlot(
    tab: AnisTab,
    icon: AnisIcon,
    iconSelected: AnisIcon,
    labelRes: Int,
    selected: AnisTab,
    onSelect: (AnisTab) -> Unit,
    compact: Boolean
) {
    val c = AnisTheme.colors
    val isSelected = selected == tab
    val tint = if (isSelected) c.gold else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .heightIn(min = if (compact) 46.dp else 54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) c.navActivePill else c.navFill.copy(alpha = 0f))
            .clickable { onSelect(tab) }
            // The selected destination is a semantic state, so a test and a screen reader can tell
            // which tab is current instead of guessing from colour.
            .semantics { this.selected = isSelected }
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = anisPainter(if (isSelected) iconSelected else icon),
            contentDescription = null,
            modifier = Modifier.size(if (compact) 21.dp else 24.dp)
        )
        Text(
            text = stringResource(labelRes),
            fontSize = if (compact) 9.sp else 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
    }
}
