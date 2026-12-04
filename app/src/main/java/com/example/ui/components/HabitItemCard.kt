package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.contrastContentColor
import com.example.ui.theme.resolveHabitAccent
import com.example.ui.viewmodel.HabitUiItem
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HabitItemCard(
    item: HabitUiItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isDragging: Boolean,
    dragHandleModifier: Modifier,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val accent = resolveHabitAccent(item.entity.accentColorHex, palette.isLightFrosted)
    val revealWidthPx = with(density) { 126.dp.toPx() }
    val swipeOffsetX = remember(item.entity.id) { Animatable(0f) }

    var menuExpanded by remember { mutableStateOf(false) }

    val revealProgress = (-swipeOffsetX.value / revealWidthPx).coerceIn(0f, 1f)

    // Haptic-style bounce scale when toggled or dragged
    val checkScale by animateFloatAsState(
        targetValue = if (item.isCompletedOnSelectedDay) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkBounce"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dragScale"
    )
    // Gentle figure-ground softening once checked off so pending habits command focus
    val titleAlpha by animateFloatAsState(
        targetValue = if (item.isCompletedOnSelectedDay) 0.54f else 1f,
        animationSpec = tween(220),
        label = "titleAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .testTag("habit_card_${item.entity.id}")
    ) {
        // Revealed Swipe-Left Action Tray (only rendered while swiping so glass stays pure)
        if (revealProgress > 0.02f) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp)
                    .alpha(revealProgress),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.editSurface)
                        .border(1.dp, palette.chartGlowStart.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable {
                            scope.launch { swipeOffsetX.animateTo(0f) }
                            onEdit()
                        }
                        .testTag("swipe_edit_${item.entity.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = palette.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_edit),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.dangerSurface)
                        .border(1.dp, palette.dangerTint.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable {
                            scope.launch { swipeOffsetX.animateTo(0f) }
                            onDelete()
                        }
                        .testTag("swipe_delete_${item.entity.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = palette.dangerTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_delete),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.dangerTint
                        )
                    }
                }
            }
        }

        // Foreground Translucent Frosted Habit Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(swipeOffsetX.value.roundToInt(), 0) }
                .pointerInput(item.entity.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                val target = if (swipeOffsetX.value < -revealWidthPx * 0.38f) {
                                    -revealWidthPx
                                } else {
                                    0f
                                }
                                swipeOffsetX.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch { swipeOffsetX.animateTo(0f) }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (swipeOffsetX.value + dragAmount).coerceIn(-revealWidthPx, 0f)
                                swipeOffsetX.snapTo(next)
                            }
                        }
                    )
                },
            elevated = item.isCompletedOnSelectedDay || isDragging,
            accentGlow = if (item.isCompletedOnSelectedDay || isDragging) accent else null,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // One-Tap Animated Glowing Checkbox with Dopamine Particle Burst
                AnimatedHabitCheckbox(
                    checked = item.isCompletedOnSelectedDay,
                    accentColor = accent,
                    modifier = Modifier
                        .scale(checkScale)
                        .testTag("habit_checkbox_${item.entity.id}"),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (swipeOffsetX.value < 0f) {
                            scope.launch { swipeOffsetX.animateTo(0f) }
                        }
                        onToggleComplete()
                    }
                )

                // Softly Tinted Glass Emoji Tile
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    accent.copy(alpha = if (palette.isLightFrosted) 0.18f else 0.22f),
                                    accent.copy(alpha = 0.06f)
                                )
                            )
                        )
                        .border(
                            width = 0.8.dp,
                            color = accent.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.entity.emoji, fontSize = 19.sp)
                }

                // Clean Title + Metadata + Visual 7-Day "Don't Break the Chain" Micro-Dots
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleComplete()
                        },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        textDecoration = if (item.isCompletedOnSelectedDay) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.alpha(titleAlpha)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${item.entity.category} · ${item.frequency.shortLabel(item.entity.customDaysMask)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (item.currentStreak > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = palette.streakFlame,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${item.currentStreak}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.streakFlame,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // 7-Day Spatial Chain Dots (instant visual pattern retention)
                    if (item.recent7DaysCompleted.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 1.dp)
                        ) {
                            item.recent7DaysCompleted.forEachIndexed { idx, done ->
                                val isLatest = idx == item.recent7DaysCompleted.lastIndex
                                Box(
                                    modifier = Modifier
                                        .width(if (isLatest) 12.dp else 6.dp)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (done) accent.copy(alpha = if (isLatest) 1f else 0.78f)
                                            else palette.divider.copy(alpha = 0.55f)
                                        )
                                )
                            }
                        }
                    }
                }

                // Subtle Drag Handle + 3-Dot Menu
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Box(
                        modifier = dragHandleModifier
                            .size(28.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = stringResource(R.string.cd_drag_reorder),
                            tint = palette.textTertiary.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("habit_menu_${item.entity.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.cd_habit_options),
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = palette.sheetBackground
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(R.string.action_edit), color = palette.textPrimary)
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.chartGlowStart)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )
                            if (canMoveUp) {
                                DropdownMenuItem(
                                    text = {
                                        Text(stringResource(R.string.action_move_up), color = palette.textPrimary)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = palette.textSecondary)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onMoveUp()
                                    }
                                )
                            }
                            if (canMoveDown) {
                                DropdownMenuItem(
                                    text = {
                                        Text(stringResource(R.string.action_move_down), color = palette.textPrimary)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = palette.textSecondary)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onMoveDown()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(R.string.action_delete), color = palette.dangerTint)
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.dangerTint)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedHabitCheckbox(
    checked: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val fillColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        animationSpec = tween(220),
        label = "checkFill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accentColor else palette.borderTopLeft.copy(alpha = 0.78f),
        animationSpec = tween(220),
        label = "checkBorder"
    )

    // Micro-reward radial sparkle burst triggered ONLY on transition from unchecked -> checked
    var previousChecked by remember { mutableStateOf(checked) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(checked) {
        if (checked && !previousChecked) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
        previousChecked = checked
    }

    Box(
        modifier = modifier
            .size(34.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (burstProgress.value > 0.01f && burstProgress.value < 0.99f) {
            Canvas(modifier = Modifier.size(38.dp)) {
                val p = burstProgress.value
                val alpha = (1f - p).coerceIn(0f, 1f)
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension * 0.52f
                val count = 8
                for (i in 0 until count) {
                    val angle = (i * (2.0 * PI / count)).toFloat()
                    val dist = maxRadius * (0.45f + 0.55f * p)
                    val pt = Offset(
                        x = center.x + cos(angle) * dist,
                        y = center.y + sin(angle) * dist
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = alpha * 0.9f),
                        radius = (2.6f * (1f - p * 0.65f)).dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(25.dp)
                .clip(CircleShape)
                .background(fillColor)
                .border(width = 1.6.dp, color = borderColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = contrastContentColor(accentColor),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
