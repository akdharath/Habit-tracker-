package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AnimatedMeshBackground
import com.example.ui.components.FrostedBottomBar
import com.example.ui.components.HabitEditorSheet
import com.example.ui.components.ThemePickerSheet
import com.example.ui.components.UndoDeleteToast
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.LuminaTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.HabitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val viewModel: HabitViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                if (state.isLightFrostedMode) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    )
                }
            }

            LuminaTheme(themeId = state.selectedTheme) {
                LuminaAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LuminaAppShell(viewModel: HabitViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed smoothly animated mesh gradient background
        AnimatedMeshBackground()

        // Active Tab Content (Today / Insights)
        AnimatedContent(
            targetState = state.activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tabTransition",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                AppTab.TODAY -> TodayScreen(
                    state = state,
                    onOpenThemePicker = viewModel::openThemePicker,
                    onSelectDay = viewModel::selectDay,
                    onJumpToToday = viewModel::jumpToToday,
                    onSelectChartMode = viewModel::selectChartMode,
                    onToggleHabit = viewModel::toggleHabitCompletion,
                    onEditHabit = viewModel::openEditModal,
                    onDeleteHabit = viewModel::deleteHabitWithUndo,
                    onMoveHabit = viewModel::moveHabit
                )
                AppTab.INSIGHTS -> InsightsScreen(
                    state = state,
                    onSelectChartMode = viewModel::selectChartMode,
                    onOpenThemePicker = viewModel::openThemePicker,
                    onNavigateBack = { viewModel.selectTab(AppTab.TODAY) }
                )
            }
        }

        // Bottom Overlay: 5-second Undo Toast + Floating Frosted Bottom Navigation Bar & + FAB
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = state.undoState != null,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                state.undoState?.let { undo ->
                    UndoDeleteToast(
                        undoState = undo,
                        onUndo = viewModel::undoDelete
                    )
                }
            }

            FrostedBottomBar(
                activeTab = state.activeTab,
                onSelectTab = viewModel::selectTab,
                onAddHabit = viewModel::openCreateModal
            )
        }

        // Frosted Create / Edit Habit Bottom Sheet Modal
        if (state.isEditorOpen) {
            HabitEditorSheet(
                editingHabit = state.editingHabit,
                onDismiss = viewModel::closeEditorModal,
                onSave = viewModel::saveHabit
            )
        }

        // Built-In Theme Studio Bottom Sheet
        if (state.isThemePickerOpen) {
            ThemePickerSheet(
                selectedTheme = state.selectedTheme,
                onSelectTheme = viewModel::selectTheme,
                onDismiss = viewModel::closeThemePicker
            )
        }
    }
}
