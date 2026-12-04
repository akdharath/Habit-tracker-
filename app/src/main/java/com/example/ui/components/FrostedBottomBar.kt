package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.AppTab

/**
 * Sleek floating frosted-glass bottom dock paired with a crisp luminous + FAB.
 * Explicitly respects WindowInsets.navigationBars via navigationBarsPadding().
 */
@Composable
fun FrostedBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onAddHabit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val pillShape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Frosted Navigation Dock
        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clip(pillShape)
                .background(palette.navBarFill)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(palette.borderTopLeft, palette.borderBottomRight)),
                    shape = pillShape
                )
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavPillItem(
                label = stringResource(R.string.nav_today),
                selectedIcon = Icons.Rounded.CheckCircle,
                unselectedIcon = Icons.Outlined.CheckCircle,
                selected = activeTab == AppTab.TODAY,
                onClick = { onSelectTab(AppTab.TODAY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_today")
            )
            NavPillItem(
                label = stringResource(R.string.nav_insights),
                selectedIcon = Icons.Rounded.AutoGraph,
                unselectedIcon = Icons.Outlined.AutoGraph,
                selected = activeTab == AppTab.INSIGHTS,
                onClick = { onSelectTab(AppTab.INSIGHTS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_insights")
            )
        }

        // Crisp Luminous + Action Button
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(palette.chartGlowStart, palette.chartGlowEnd)
                    )
                )
                .border(
                    width = 1.dp,
                    color = palette.borderTopLeft,
                    shape = CircleShape
                )
                .clickable(onClick = onAddHabit)
                .testTag("add_habit_fab"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_habit),
                tint = palette.onAccentPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val itemShape = RoundedCornerShape(22.dp)

    Row(
        modifier = modifier
            .height(46.dp)
            .clip(itemShape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(
                        listOf(
                            palette.chartGlowStart.copy(alpha = if (palette.isLightFrosted) 0.18f else 0.28f),
                            palette.chartGlowEnd.copy(alpha = if (palette.isLightFrosted) 0.12f else 0.20f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) palette.textPrimary else palette.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) palette.textPrimary else palette.textSecondary,
            modifier = Modifier.padding(start = 7.dp)
        )
    }
}
