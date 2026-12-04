package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.DeletedHabitUndoState

/**
 * 5-second glassmorphic Undo Toast with live countdown bar.
 */
@Composable
fun UndoDeleteToast(
    undoState: DeletedHabitUndoState,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.navBarFill)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(palette.borderTopLeft, palette.dangerTint.copy(alpha = 0.45f))),
                shape = shape
            )
            .testTag("undo_delete_toast")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.habit_deleted_message, undoState.habit.name),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(listOf(palette.chartGlowStart, palette.chartGlowEnd))
                    )
                    .clickable(onClick = onUndo)
                    .testTag("undo_delete_button")
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_undo),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.onAccentPrimary
                )
            }
        }

        // Smooth 5-second countdown progress strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(palette.divider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(undoState.remainingFraction.coerceIn(0f, 1f))
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(palette.chartGlowStart, palette.chartGlowEnd))
                    )
            )
        }
    }
}
