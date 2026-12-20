package com.anis.app.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.R
import com.anis.app.ui.theme.AnisTheme

enum class AnisTab(val tag: String) {
    LISTEN("nav_listen"), LIBRARY("nav_library"), HOME("nav_home"), PRAYER("nav_prayer"), AZKAR("nav_azkar")
}

/**
 * Floating bar with five slots and Home raised in the centre. The order is written start-to-end so
 * RTL mirrors it automatically: Listening, Library, Home, Prayer, Azkar.
 */
@Composable
fun AnisBottomBar(selected: AnisTab, onSelect: (AnisTab) -> Unit, modifier: Modifier = Modifier) {
    val c = AnisTheme.colors
    val shape = RoundedCornerShape(28.dp)
    // A short screen gets a shorter bar and smaller type, so five labels always fit above the
    // system navigation area instead of being clipped by it.
    val compact = LocalConfiguration.current.screenHeightDp < 640 ||
        LocalConfiguration.current.screenWidthDp < 360
    val barHeight = if (compact) 60.dp else 72.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (compact) 10.dp else 16.dp)
            .height(barHeight)
            .clip(shape)
            .background(c.navFill)
            .border(1.dp, c.glassBorder, shape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavSlot(AnisTab.LISTEN, Icons.Rounded.Headphones, R.string.nav_listen, selected, onSelect, compact = compact)
        NavSlot(AnisTab.LIBRARY, Icons.Rounded.AutoStories, R.string.nav_library, selected, onSelect, compact = compact)
        NavSlot(AnisTab.HOME, Icons.Rounded.Home, R.string.nav_home, selected, onSelect, raised = true, compact = compact)
        NavSlot(AnisTab.PRAYER, Icons.Rounded.Mosque, R.string.nav_prayer, selected, onSelect, compact = compact)
        NavSlot(AnisTab.AZKAR, Icons.Rounded.Spa, R.string.nav_azkar, selected, onSelect, compact = compact)
    }
}

@Composable
private fun NavSlot(
    tab: AnisTab,
    icon: ImageVector,
    labelRes: Int,
    selected: AnisTab,
    onSelect: (AnisTab) -> Unit,
    raised: Boolean = false,
    compact: Boolean = false
) {
    val c = AnisTheme.colors
    val isSelected = selected == tab
    val tint = if (isSelected) c.gold else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .heightIn(min = if (compact) 40.dp else 48.dp)
            .offset(y = if (raised) (if (compact) (-8).dp else (-14).dp) else 0.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) c.navActivePill else c.navFill.copy(alpha = 0f))
            .clickable { onSelect(tab) }
            // The selected destination is a semantic state, so a test (and a screen reader) can tell
            // which tab is current instead of guessing from colour.
            .semantics { this.selected = isSelected }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (raised) (if (compact) 36.dp else 44.dp) else (if (compact) 26.dp else 30.dp))
                .clip(CircleShape)
                .background(if (raised) c.purpleDeep else c.navFill.copy(alpha = 0f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (raised) c.gold else tint,
                modifier = Modifier.size(if (raised) (if (compact) 22.dp else 26.dp) else (if (compact) 19.dp else 22.dp)))
        }
        if (!raised) {
            Text(
                text = stringResource(labelRes),
                fontSize = if (compact) 9.sp else 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) c.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
