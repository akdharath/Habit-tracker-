package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.paletteForTheme

@Composable
fun ThemeTriggerPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val shape = CircleShape

    Row(
        modifier = modifier
            .height(42.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(palette.cardElevatedFillTop, palette.cardFillBottom))
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(palette.borderTopLeft, palette.borderBottomRight)),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(palette.chartGlowStart, palette.chartGlowEnd)
                    )
                )
                .border(0.8.dp, palette.borderTopLeft, CircleShape)
        )
        Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = stringResource(R.string.cd_open_theme_studio),
            tint = palette.textPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    selectedTheme: AppThemeId,
    onSelectTheme: (AppThemeId) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.chartGlowStart.copy(alpha = 0.28f), palette.chartGlowEnd.copy(alpha = 0.22f))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(listOf(palette.chartGlowStart, palette.chartGlowEnd)),
                                RoundedCornerShape(13.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stringResource(R.string.theme_studio_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.theme_studio_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_theme_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_modal),
                        tint = palette.textSecondary
                    )
                }
            }

            // 2-Column Live Mini-Glass Preview Grid of All Themes
            val themes = AppThemeId.entries
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                themes.chunked(2).forEach { rowThemes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowThemes.forEach { themeId ->
                            ThemePreviewCard(
                                themeId = themeId,
                                isSelected = themeId == selectedTheme,
                                onClick = { onSelectTheme(themeId) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowThemes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    themeId: AppThemeId,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePalette = LocalGlassPalette.current
    val previewPalette = paletteForTheme(themeId)
    val cardShape = RoundedCornerShape(18.dp)

    val outerBorderBrush = if (isSelected) {
        Brush.linearGradient(listOf(activePalette.chartGlowStart, activePalette.chartGlowEnd))
    } else {
        Brush.linearGradient(listOf(activePalette.borderTopLeft.copy(alpha = 0.55f), activePalette.borderBottomRight))
    }

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    listOf(activePalette.cardElevatedFillTop, activePalette.cardFillBottom)
                )
            )
            .border(
                width = if (isSelected) 1.6.dp else 0.9.dp,
                brush = outerBorderBrush,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .testTag("theme_option_${themeId.key}")
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Live Mini Glassmorphism Canvas Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(0.8.dp, previewPalette.borderTopLeft.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = previewPalette.meshBase)

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(previewPalette.meshOrbPrimary.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.25f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.22f, h * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(previewPalette.meshOrbSecondary.copy(alpha = 0.68f), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.35f),
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.82f, h * 0.35f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(previewPalette.meshOrbHighlight.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(w * 0.52f, h * 0.90f),
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * 0.52f, h * 0.90f)
                )
            }

            // Mini Frosted Glass Card Mockup inside the preview
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(previewPalette.cardFillTop)
                    .border(0.6.dp, previewPalette.borderTopLeft.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(previewPalette.chartGlowStart, previewPalette.chartGlowEnd)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(previewPalette.chartGlowStart, previewPalette.chartGlowEnd)
                            )
                        )
                )
            }

            // Selected Badge Checkmark
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(previewPalette.chartGlowStart, previewPalette.chartGlowEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = previewPalette.onAccentPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        // Theme Title, Subtitle & Swatch Dots
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = themeId.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = activePalette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = themeId.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = activePalette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                themeId.previewSwatches.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(0.6.dp, activePalette.borderTopLeft.copy(alpha = 0.6f), CircleShape)
                    )
                }
            }
        }
    }
}
