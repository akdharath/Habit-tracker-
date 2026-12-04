package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HabitEntity
import com.example.data.HabitFrequency
import com.example.ui.theme.HabitAccentOptions
import com.example.ui.theme.HabitCategories
import com.example.ui.theme.HabitEmojis
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.contrastContentColor
import com.example.ui.theme.resolveHabitAccent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    editingHabit: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        emoji: String,
        category: String,
        accentColorHex: Long,
        frequency: HabitFrequency,
        customDaysMask: Int
    ) -> Unit
) {
    val palette = LocalGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(editingHabit) { mutableStateOf(editingHabit?.name ?: "") }
    var nameError by remember { mutableStateOf(false) }
    var selectedEmoji by remember(editingHabit) { mutableStateOf(editingHabit?.emoji ?: HabitEmojis.first()) }
    var selectedCategory by remember(editingHabit) { mutableStateOf(editingHabit?.category ?: HabitCategories.first()) }
    var selectedColorHex by remember(editingHabit) {
        mutableLongStateOf(editingHabit?.accentColorHex ?: HabitAccentOptions.first().colorHex)
    }
    var selectedFrequency by remember(editingHabit) {
        mutableStateOf(
            editingHabit?.let { HabitFrequency.fromKey(it.frequencyKey) } ?: HabitFrequency.DAILY
        )
    }
    var customDaysMask by remember(editingHabit) {
        mutableIntStateOf(editingHabit?.customDaysMask ?: HabitFrequency.MASK_MWF)
    }

    val activeAccent = resolveHabitAccent(selectedColorHex, palette.isLightFrosted)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground,
        contentColor = palette.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        scrimColor = Color.Black.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Modal Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(activeAccent.copy(alpha = 0.22f))
                            .border(1.dp, activeAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = selectedEmoji, fontSize = 20.sp)
                    }
                    Text(
                        text = if (editingHabit == null) {
                            stringResource(R.string.modal_create_title)
                        } else {
                            stringResource(R.string.modal_edit_title)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_modal),
                        tint = palette.textSecondary
                    )
                }
            }

            // Habit Name Input
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.label_habit_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError && it.isNotBlank()) nameError = false
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.placeholder_habit_name),
                            color = palette.textTertiary
                        )
                    },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.error_habit_name_empty), color = palette.dangerTint) }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeAccent,
                        unfocusedBorderColor = palette.borderTopLeft.copy(alpha = 0.45f),
                        focusedContainerColor = palette.pillFill,
                        unfocusedContainerColor = palette.pillFill,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        cursorColor = activeAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_name_input")
                )
            }

            // Emoji Picker Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_icon_picker),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitEmojis.forEach { emoji ->
                        val isSelected = emoji == selectedEmoji
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (isSelected) activeAccent.copy(alpha = 0.25f) else palette.pillFill
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) activeAccent else palette.divider,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .clickable { selectedEmoji = emoji }
                                .testTag("emoji_option_$emoji"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }
            }

            // Category Tag Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_category),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitCategories.forEach { cat ->
                        val isSelected = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) activeAccent.copy(alpha = 0.24f) else palette.pillFill
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) activeAccent else palette.divider,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedCategory = cat }
                                .testTag("category_chip_${cat.lowercase()}")
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) palette.textPrimary else palette.textSecondary
                            )
                        }
                    }
                }
            }

            // Accent Color Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_accent_color),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HabitAccentOptions.forEach { option ->
                        val isSelected = option.colorHex == selectedColorHex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(option.color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) palette.textPrimary else palette.borderTopLeft.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = option.colorHex }
                                .testTag("color_swatch_${option.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = option.name,
                                    tint = contrastContentColor(option.color),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Frequency Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.label_frequency),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                GlassSegmentedControl(
                    options = listOf(
                        HabitFrequency.DAILY to stringResource(R.string.freq_daily),
                        HabitFrequency.WEEKDAYS to stringResource(R.string.freq_weekdays),
                        HabitFrequency.WEEKENDS to stringResource(R.string.freq_weekends),
                        HabitFrequency.CUSTOM to stringResource(R.string.freq_custom)
                    ),
                    selected = selectedFrequency,
                    onSelect = { selectedFrequency = it },
                    modifier = Modifier.fillMaxWidth(),
                    testTagPrefix = "freq"
                )

                AnimatedVisibility(visible = selectedFrequency == HabitFrequency.CUSTOM) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_custom_days),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textTertiary
                        )
                        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            dayLabels.forEachIndexed { idx, letter ->
                                val bit = 1 shl idx
                                val active = (customDaysMask and bit) != 0
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (active) activeAccent.copy(alpha = 0.28f) else palette.pillFill)
                                        .border(
                                            width = if (active) 1.5.dp else 1.dp,
                                            color = if (active) activeAccent else palette.divider,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            val toggled = customDaysMask xor bit
                                            if (toggled != 0) customDaysMask = toggled
                                        }
                                        .testTag("custom_day_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) palette.textPrimary else palette.textTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Luminous Monochrome Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.chartGlowStart, palette.chartGlowEnd)
                        )
                    )
                    .border(1.dp, palette.borderTopLeft, RoundedCornerShape(18.dp))
                    .clickable {
                        if (name.isBlank()) {
                            nameError = true
                        } else {
                            val maskToSave = when (selectedFrequency) {
                                HabitFrequency.DAILY -> HabitFrequency.MASK_ALL_DAYS
                                HabitFrequency.WEEKDAYS -> HabitFrequency.MASK_WEEKDAYS
                                HabitFrequency.WEEKENDS -> HabitFrequency.MASK_WEEKENDS
                                HabitFrequency.CUSTOM -> customDaysMask
                            }
                            onSave(
                                name.trim(),
                                selectedEmoji,
                                selectedCategory,
                                selectedColorHex,
                                selectedFrequency,
                                maskToSave
                            )
                        }
                    }
                    .testTag("save_habit_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (editingHabit == null) {
                        stringResource(R.string.button_create_habit)
                    } else {
                        stringResource(R.string.button_save_changes)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.onAccentPrimary
                )
            }
        }
    }
}
