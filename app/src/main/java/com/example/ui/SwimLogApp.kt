package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SwimDateUtils
import com.example.data.formatDistanceCompact
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CheckInEditorSheet
import com.example.ui.screens.CheckInHomeScreen
import com.example.ui.screens.DeleteSessionDialog
import com.example.ui.screens.MonthlyGoalDialog
import com.example.ui.screens.StatsScreen

private data class SwimNavItem(
    val tab: SwimTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val swimNavItems = listOf(
    SwimNavItem(
        tab = SwimTab.CHECK_IN,
        labelRes = R.string.tab_check_in,
        selectedIcon = Icons.Filled.Pool,
        unselectedIcon = Icons.Outlined.Pool,
        testTag = "nav_tab_check_in",
    ),
    SwimNavItem(
        tab = SwimTab.CALENDAR,
        labelRes = R.string.tab_calendar,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_calendar",
    ),
    SwimNavItem(
        tab = SwimTab.STATS,
        labelRes = R.string.tab_stats,
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_tab_stats",
    ),
)

@Composable
fun SwimLogApp(
    viewModel: SwimViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Return to main CHECK_IN tab when pressing system back on secondary tabs
    BackHandler(enabled = state.currentTab != SwimTab.CHECK_IN) {
        viewModel.selectTab(SwimTab.CHECK_IN)
    }

    LaunchedEffect(viewModel) {
        viewModel.feedbackEvents.collect { event ->
            val msg = when (event) {
                is SwimFeedbackEvent.CheckInAdded ->
                    context.getString(R.string.snackbar_checkin_added, event.distanceMeters)
                SwimFeedbackEvent.CheckInUpdated ->
                    context.getString(R.string.snackbar_checkin_updated)
                SwimFeedbackEvent.CheckInDeleted ->
                    context.getString(R.string.snackbar_checkin_deleted)
                is SwimFeedbackEvent.GoalUpdated ->
                    context.getString(R.string.snackbar_goal_updated, formatDistanceCompact(event.newGoalMeters))
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        FloatingActionButton(
                            onClick = { viewModel.openNewCheckIn() },
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .testTag("rail_fab_checkin"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.action_check_in_now),
                            )
                        }
                    },
                ) {
                    swimNavItems.forEach { item ->
                        val selected = state.currentTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes),
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            modifier = Modifier.testTag(item.testTag),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            swimNavItems.forEach { item ->
                                val selected = state.currentTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    modifier = Modifier.testTag(item.testTag),
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (!useNavRail && state.currentTab != SwimTab.STATS) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                val dateKey = if (state.currentTab == SwimTab.CALENDAR) {
                                    state.selectedCalendarDay ?: state.todayKey
                                } else {
                                    state.todayKey
                                }
                                viewModel.openNewCheckIn(dateKey)
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                )
                            },
                            text = { Text(stringResource(R.string.action_check_in_now)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_checkin"),
                        )
                    }
                },
            ) { innerPadding ->
                Crossfade(
                    targetState = state.currentTab,
                    label = "swim_tab_transition",
                ) { tab ->
                    when (tab) {
                        SwimTab.CHECK_IN -> CheckInHomeScreen(
                            state = state,
                            onCheckInClick = { viewModel.openNewCheckIn() },
                            onDayCheckInClick = { dateKey -> viewModel.openNewCheckIn(dateKey) },
                            onEditGoalClick = { viewModel.openGoalDialog() },
                            onViewAllCalendarClick = { viewModel.selectTab(SwimTab.CALENDAR) },
                            onSessionClick = { viewModel.openEditCheckIn(it) },
                            onSessionDeleteClick = { viewModel.requestDeleteSession(it) },
                            contentPadding = innerPadding,
                        )

                        SwimTab.CALENDAR -> CalendarScreen(
                            state = state,
                            onPrevMonth = { viewModel.navigatePreviousMonth() },
                            onNextMonth = { viewModel.navigateNextMonth() },
                            onSelectDay = { viewModel.selectCalendarDay(it) },
                            onSelectStroke = { viewModel.selectStrokeFilter(it) },
                            onAddForDate = { viewModel.openNewCheckIn(it) },
                            onSessionClick = { viewModel.openEditCheckIn(it) },
                            onSessionDeleteClick = { viewModel.requestDeleteSession(it) },
                            contentPadding = innerPadding,
                        )

                        SwimTab.STATS -> StatsScreen(
                            state = state,
                            onEditGoalClick = { viewModel.openGoalDialog() },
                            onSelectDefaultPool = { viewModel.updateDefaultPoolType(it) },
                            contentPadding = innerPadding,
                        )
                    }
                }
            }
        }
    }

    if (state.isEditorOpen) {
        CheckInEditorSheet(
            editingSession = state.editingSession,
            presetDateKey = state.presetEditorDateKey ?: SwimDateUtils.todayKey(),
            defaultPoolType = state.preferences.defaultPoolType,
            timerRunning = state.timerRunning,
            timerElapsedSeconds = state.timerElapsedSeconds,
            onToggleTimer = { viewModel.toggleTimer() },
            onResetTimer = { viewModel.resetTimer() },
            onDismiss = { viewModel.closeEditor() },
            onSave = { existingId, dateKey, dist, dur, stroke, pool, mood, note ->
                viewModel.saveSession(
                    existingId = existingId,
                    dateKey = dateKey,
                    distanceMeters = dist,
                    durationMinutes = dur,
                    stroke = stroke,
                    poolType = pool,
                    mood = mood,
                    note = note,
                )
            },
            onRequestDelete = state.editingSession?.let { session ->
                { viewModel.requestDeleteSession(session) }
            },
        )
    }

    if (state.isGoalDialogOpen) {
        MonthlyGoalDialog(
            currentGoalMeters = state.preferences.monthlyGoalMeters,
            onDismiss = { viewModel.dismissGoalDialog() },
            onConfirm = { viewModel.saveMonthlyGoal(it) },
        )
    }

    if (state.sessionPendingDelete != null) {
        DeleteSessionDialog(
            onDismiss = { viewModel.dismissDeleteDialog() },
            onConfirm = { viewModel.confirmDeleteSession() },
        )
    }
}
