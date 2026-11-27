package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PoolType
import com.example.data.SwimDateUtils
import com.example.data.SwimMood
import com.example.data.SwimRepository
import com.example.data.SwimSession
import com.example.data.SwimStroke
import com.example.data.SwimUserPreferences
import com.example.data.SwimYearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SwimTab {
    CHECK_IN,
    CALENDAR,
    STATS,
}

data class WeekDayCheckIn(
    val dateKey: Int,
    val weekdayLabel: String,
    val dayNumber: Int,
    val isToday: Boolean,
    val totalMeters: Int,
    val sessionCount: Int,
) {
    val isCheckedIn: Boolean get() = sessionCount > 0
}

data class DailyChartPoint(
    val dateKey: Int,
    val label: String,
    val totalMeters: Int,
)

data class StrokeStat(
    val stroke: SwimStroke,
    val totalMeters: Int,
    val sessionCount: Int,
    val fraction: Float,
)

data class SwimMilestone(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressText: String,
)

sealed interface SwimFeedbackEvent {
    data class CheckInAdded(val distanceMeters: Int) : SwimFeedbackEvent
    data object CheckInUpdated : SwimFeedbackEvent
    data object CheckInDeleted : SwimFeedbackEvent
    data class GoalUpdated(val newGoalMeters: Int) : SwimFeedbackEvent
}

private data class SwimLocalControlsState(
    val currentTab: SwimTab = SwimTab.CHECK_IN,
    val calendarMonth: SwimYearMonth = SwimDateUtils.currentYearMonth(),
    val selectedCalendarDay: Int? = null,
    val selectedStrokeFilter: SwimStroke? = null,
    val isEditorOpen: Boolean = false,
    val editingSession: SwimSession? = null,
    val presetEditorDateKey: Int? = null,
    val isGoalDialogOpen: Boolean = false,
    val sessionPendingDelete: SwimSession? = null,
    val timerRunning: Boolean = false,
    val timerElapsedSeconds: Int = 0,
)

data class SwimUiState(
    val isLoading: Boolean = true,
    val currentTab: SwimTab = SwimTab.CHECK_IN,
    val sessions: List<SwimSession> = emptyList(),
    val preferences: SwimUserPreferences = SwimUserPreferences(),
    val todayKey: Int = SwimDateUtils.todayKey(),
    val todayCheckedIn: Boolean = false,
    val todayMeters: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val thisMonthMeters: Int = 0,
    val thisMonthSessions: Int = 0,
    val monthlyProgressFraction: Float = 0f,
    val weekDays: List<WeekDayCheckIn> = emptyList(),
    val weekCheckedDaysCount: Int = 0,
    val totalDistanceMeters: Int = 0,
    val totalSessions: Int = 0,
    val totalDurationMinutes: Int = 0,
    val totalCalories: Int = 0,
    val averagePaceSecondsPer100m: Int = 0,
    val last7DaysPoints: List<DailyChartPoint> = emptyList(),
    val strokeStats: List<StrokeStat> = emptyList(),
    val milestones: List<SwimMilestone> = emptyList(),
    val calendarMonth: SwimYearMonth = SwimDateUtils.currentYearMonth(),
    val selectedCalendarDay: Int? = null,
    val selectedStrokeFilter: SwimStroke? = null,
    val calendarDayDistances: Map<Int, Int> = emptyMap(),
    val filteredCalendarSessions: List<SwimSession> = emptyList(),
    val isEditorOpen: Boolean = false,
    val editingSession: SwimSession? = null,
    val presetEditorDateKey: Int? = null,
    val isGoalDialogOpen: Boolean = false,
    val sessionPendingDelete: SwimSession? = null,
    val timerRunning: Boolean = false,
    val timerElapsedSeconds: Int = 0,
)

class SwimViewModel(
    private val repository: SwimRepository,
) : ViewModel() {

    private val localControls = MutableStateFlow(SwimLocalControlsState())
    private val _feedbackEvents = MutableSharedFlow<SwimFeedbackEvent>()
    val feedbackEvents: SharedFlow<SwimFeedbackEvent> = _feedbackEvents.asSharedFlow()

    private var timerJob: Job? = null

    val uiState: StateFlow<SwimUiState> = combine(
        repository.sessionsFlow,
        repository.preferencesFlow,
        localControls,
    ) { sessions, prefs, controls ->
        buildUiState(sessions, prefs, controls)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SwimUiState(isLoading = true),
    )

    private fun buildUiState(
        sessions: List<SwimSession>,
        prefs: SwimUserPreferences,
        controls: SwimLocalControlsState,
    ): SwimUiState {
        val today = SwimDateUtils.todayKey()
        val currentYm = SwimDateUtils.currentYearMonth()

        val sessionsByDay = sessions.groupBy { it.dateKey }
        val checkedDates = sessionsByDay.keys

        val todaySessions = sessionsByDay[today].orEmpty()
        val todayMeters = todaySessions.sumOf { it.distanceMeters }

        val currentStreak = SwimDateUtils.computeCurrentStreak(checkedDates, today)
        val longestStreak = SwimDateUtils.computeLongestStreak(checkedDates)

        val thisMonthSessionsList = sessions.filter { SwimDateUtils.yearMonthOf(it.dateKey) == currentYm }
        val thisMonthMeters = thisMonthSessionsList.sumOf { it.distanceMeters }
        val goalMeters = prefs.monthlyGoalMeters.coerceAtLeast(1)
        val monthlyProgress = (thisMonthMeters.toFloat() / goalMeters.toFloat()).coerceIn(0f, 1f)

        val weekKeys = SwimDateUtils.weekDaysOf(today)
        val weekDays = weekKeys.map { key ->
            val daySessions = sessionsByDay[key].orEmpty()
            WeekDayCheckIn(
                dateKey = key,
                weekdayLabel = SwimDateUtils.weekdayShortLabel(key),
                dayNumber = SwimDateUtils.dayOf(key),
                isToday = key == today,
                totalMeters = daySessions.sumOf { it.distanceMeters },
                sessionCount = daySessions.size,
            )
        }

        val totalDistance = sessions.sumOf { it.distanceMeters }
        val totalDuration = sessions.sumOf { it.durationMinutes }
        val totalCalories = sessions.sumOf { it.estimatedCalories }
        val avgPace = if (totalDistance > 0 && totalDuration > 0) {
            ((totalDuration * 60.0) / (totalDistance / 100.0)).roundToInt()
        } else {
            0
        }

        val last7Days = SwimDateUtils.lastNDays(today, 7).map { key ->
            val meters = sessionsByDay[key].orEmpty().sumOf { it.distanceMeters }
            DailyChartPoint(
                dateKey = key,
                label = if (key == today) "今天" else SwimDateUtils.formatMonthDayShort(key),
                totalMeters = meters,
            )
        }

        val strokeStats = SwimStroke.entries.mapNotNull { stroke ->
            val matching = sessions.filter { it.stroke == stroke }
            if (matching.isEmpty()) {
                null
            } else {
                val meters = matching.sumOf { it.distanceMeters }
                StrokeStat(
                    stroke = stroke,
                    totalMeters = meters,
                    sessionCount = matching.size,
                    fraction = if (totalDistance > 0) meters.toFloat() / totalDistance.toFloat() else 0f,
                )
            }
        }.sortedByDescending { it.totalMeters }

        val maxSingleDistance = sessions.maxOfOrNull { it.distanceMeters } ?: 0
        val distinctStrokes = sessions.map { it.stroke }.toSet().size
        val milestones = listOf(
            SwimMilestone(
                id = "first_swim",
                title = "初次入水",
                subtitle = "完成第 1 次游泳打卡",
                unlocked = sessions.isNotEmpty(),
                progressText = "${sessions.size.coerceAtMost(1)}/1",
            ),
            SwimMilestone(
                id = "single_1k",
                title = "破千米关",
                subtitle = "单次游泳达到 1000 米",
                unlocked = maxSingleDistance >= 1000,
                progressText = "${maxSingleDistance.coerceAtMost(1000)}/1000m",
            ),
            SwimMilestone(
                id = "streak_3",
                title = "三日连游",
                subtitle = "连续 3 天坚持打卡",
                unlocked = longestStreak >= 3,
                progressText = "${longestStreak.coerceAtMost(3)}/3天",
            ),
            SwimMilestone(
                id = "total_5k",
                title = "碧波健将",
                subtitle = "累计游完 5 公里",
                unlocked = totalDistance >= 5000,
                progressText = "${(totalDistance / 1000.0).coerceAtMost(5.0).let { "%.1f".format(it) }}/5km",
            ),
            SwimMilestone(
                id = "all_rounder",
                title = "全能泳者",
                subtitle = "打卡过 3 种以上泳姿",
                unlocked = distinctStrokes >= 3,
                progressText = "${distinctStrokes.coerceAtMost(3)}/3种",
            ),
            SwimMilestone(
                id = "total_20k",
                title = "耐力之星",
                subtitle = "累计游完 20 公里",
                unlocked = totalDistance >= 20000,
                progressText = "${(totalDistance / 1000.0).coerceAtMost(20.0).let { "%.1f".format(it) }}/20km",
            ),
        )

        val calMonthSessions = sessions.filter {
            SwimDateUtils.yearMonthOf(it.dateKey) == controls.calendarMonth
        }
        val calDayDistances = calMonthSessions
            .groupBy { it.dateKey }
            .mapValues { (_, list) -> list.sumOf { it.distanceMeters } }

        val filteredCal = calMonthSessions.filter { session ->
            val matchDay = controls.selectedCalendarDay == null || session.dateKey == controls.selectedCalendarDay
            val matchStroke = controls.selectedStrokeFilter == null || session.stroke == controls.selectedStrokeFilter
            matchDay && matchStroke
        }

        return SwimUiState(
            isLoading = false,
            currentTab = controls.currentTab,
            sessions = sessions,
            preferences = prefs,
            todayKey = today,
            todayCheckedIn = todaySessions.isNotEmpty(),
            todayMeters = todayMeters,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            thisMonthMeters = thisMonthMeters,
            thisMonthSessions = thisMonthSessionsList.size,
            monthlyProgressFraction = monthlyProgress,
            weekDays = weekDays,
            weekCheckedDaysCount = weekDays.count { it.isCheckedIn },
            totalDistanceMeters = totalDistance,
            totalSessions = sessions.size,
            totalDurationMinutes = totalDuration,
            totalCalories = totalCalories,
            averagePaceSecondsPer100m = avgPace,
            last7DaysPoints = last7Days,
            strokeStats = strokeStats,
            milestones = milestones,
            calendarMonth = controls.calendarMonth,
            selectedCalendarDay = controls.selectedCalendarDay,
            selectedStrokeFilter = controls.selectedStrokeFilter,
            calendarDayDistances = calDayDistances,
            filteredCalendarSessions = filteredCal,
            isEditorOpen = controls.isEditorOpen,
            editingSession = controls.editingSession,
            presetEditorDateKey = controls.presetEditorDateKey,
            isGoalDialogOpen = controls.isGoalDialogOpen,
            sessionPendingDelete = controls.sessionPendingDelete,
            timerRunning = controls.timerRunning,
            timerElapsedSeconds = controls.timerElapsedSeconds,
        )
    }

    fun selectTab(tab: SwimTab) {
        localControls.update { it.copy(currentTab = tab) }
    }

    fun navigatePreviousMonth() {
        localControls.update {
            it.copy(
                calendarMonth = it.calendarMonth.previous(),
                selectedCalendarDay = null,
            )
        }
    }

    fun navigateNextMonth() {
        localControls.update {
            it.copy(
                calendarMonth = it.calendarMonth.next(),
                selectedCalendarDay = null,
            )
        }
    }

    fun selectCalendarDay(dateKey: Int?) {
        localControls.update { current ->
            val nextDay = if (current.selectedCalendarDay == dateKey) null else dateKey
            current.copy(selectedCalendarDay = nextDay)
        }
    }

    fun selectStrokeFilter(stroke: SwimStroke?) {
        localControls.update { it.copy(selectedStrokeFilter = stroke) }
    }

    fun openNewCheckIn(presetDateKey: Int? = null) {
        localControls.update {
            it.copy(
                isEditorOpen = true,
                editingSession = null,
                presetEditorDateKey = presetDateKey ?: SwimDateUtils.todayKey(),
            )
        }
    }

    fun openEditCheckIn(session: SwimSession) {
        localControls.update {
            it.copy(
                isEditorOpen = true,
                editingSession = session,
                presetEditorDateKey = session.dateKey,
            )
        }
    }

    fun closeEditor() {
        pauseTimer()
        localControls.update {
            it.copy(
                isEditorOpen = false,
                editingSession = null,
            )
        }
    }

    fun saveSession(
        existingId: Long?,
        dateKey: Int,
        distanceMeters: Int,
        durationMinutes: Int,
        stroke: SwimStroke,
        poolType: PoolType,
        mood: SwimMood,
        note: String,
    ) {
        viewModelScope.launch {
            if (existingId != null && existingId > 0L) {
                val existing = uiState.value.sessions.firstOrNull { it.id == existingId }
                repository.updateSession(
                    SwimSession(
                        id = existingId,
                        dateKey = dateKey,
                        distanceMeters = distanceMeters,
                        durationMinutes = durationMinutes,
                        stroke = stroke,
                        poolType = poolType,
                        mood = mood,
                        note = note,
                        createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
                    ),
                )
                closeEditor()
                resetTimer()
                _feedbackEvents.emit(SwimFeedbackEvent.CheckInUpdated)
            } else {
                repository.addSession(
                    SwimSession(
                        dateKey = dateKey,
                        distanceMeters = distanceMeters,
                        durationMinutes = durationMinutes,
                        stroke = stroke,
                        poolType = poolType,
                        mood = mood,
                        note = note,
                    ),
                )
                closeEditor()
                resetTimer()
                _feedbackEvents.emit(SwimFeedbackEvent.CheckInAdded(distanceMeters))
            }
        }
    }

    fun requestDeleteSession(session: SwimSession) {
        localControls.update { it.copy(sessionPendingDelete = session) }
    }

    fun dismissDeleteDialog() {
        localControls.update { it.copy(sessionPendingDelete = null) }
    }

    fun confirmDeleteSession() {
        val target = localControls.value.sessionPendingDelete ?: return
        viewModelScope.launch {
            repository.deleteSession(target.id)
            localControls.update {
                it.copy(
                    sessionPendingDelete = null,
                    isEditorOpen = if (it.editingSession?.id == target.id) false else it.isEditorOpen,
                    editingSession = if (it.editingSession?.id == target.id) null else it.editingSession,
                )
            }
            _feedbackEvents.emit(SwimFeedbackEvent.CheckInDeleted)
        }
    }

    fun openGoalDialog() {
        localControls.update { it.copy(isGoalDialogOpen = true) }
    }

    fun dismissGoalDialog() {
        localControls.update { it.copy(isGoalDialogOpen = false) }
    }

    fun saveMonthlyGoal(meters: Int) {
        viewModelScope.launch {
            repository.updateMonthlyGoal(meters)
            localControls.update { it.copy(isGoalDialogOpen = false) }
            _feedbackEvents.emit(SwimFeedbackEvent.GoalUpdated(meters))
        }
    }

    fun updateDefaultPoolType(poolType: PoolType) {
        viewModelScope.launch {
            repository.updateDefaultPoolType(poolType)
        }
    }

    fun toggleTimer() {
        if (localControls.value.timerRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        localControls.update { it.copy(timerRunning = true) }
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                localControls.update { it.copy(timerElapsedSeconds = it.timerElapsedSeconds + 1) }
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        localControls.update { it.copy(timerRunning = false) }
    }

    fun resetTimer() {
        pauseTimer()
        localControls.update { it.copy(timerElapsedSeconds = 0) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}

class SwimViewModelFactory(
    private val repository: SwimRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SwimViewModel::class.java)) {
            return SwimViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
