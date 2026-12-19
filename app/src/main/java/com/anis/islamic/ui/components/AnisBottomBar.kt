package com.anis.islamic.ui.components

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.islamic.R
import com.anis.islamic.ui.theme.AnisTheme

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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 16.dp)
            .height(72.dp)
            .clip(shape)
            .background(c.navFill)
            .border(1.dp, c.glassBorder, shape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavSlot(AnisTab.LISTEN, Icons.Rounded.Headphones, R.string.nav_listen, selected, onSelect)
        NavSlot(AnisTab.LIBRARY, Icons.Rounded.AutoStories, R.string.nav_library, selected, onSelect)
        NavSlot(AnisTab.HOME, Icons.Rounded.Home, R.string.nav_home, selected, onSelect, raised = true)
        NavSlot(AnisTab.PRAYER, Icons.Rounded.Mosque, R.string.nav_prayer, selected, onSelect)
        NavSlot(AnisTab.AZKAR, Icons.Rounded.Spa, R.string.nav_azkar, selected, onSelect)
    }
}

@Composable
private fun NavSlot(
    tab: AnisTab,
    icon: ImageVector,
    labelRes: Int,
    selected: AnisTab,
    onSelect: (AnisTab) -> Unit,
    raised: Boolean = false
) {
    val c = AnisTheme.colors
    val isSelected = selected == tab
    val tint = if (isSelected) c.gold else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .offset(y = if (raised) (-14).dp else 0.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) c.navActivePill else c.navFill.copy(alpha = 0f))
            .clickable { onSelect(tab) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (raised) 44.dp else 30.dp)
                .clip(CircleShape)
                .background(if (raised) c.purpleDeep else c.navFill.copy(alpha = 0f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (raised) c.gold else tint,
                modifier = Modifier.size(if (raised) 26.dp else 22.dp))
        }
        if (!raised) {
            Text(
                text = stringResource(labelRes),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) c.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
