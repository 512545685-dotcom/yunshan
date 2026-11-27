package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PoolType
import com.example.data.SwimDateUtils
import com.example.data.SwimMood
import com.example.data.SwimSession
import com.example.data.SwimStroke
import com.example.data.formatPace
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CheckInEditorSheet(
    editingSession: SwimSession?,
    presetDateKey: Int,
    defaultPoolType: PoolType,
    timerRunning: Boolean,
    timerElapsedSeconds: Int,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long?,
        dateKey: Int,
        distanceMeters: Int,
        durationMinutes: Int,
        stroke: SwimStroke,
        poolType: PoolType,
        mood: SwimMood,
        note: String,
    ) -> Unit,
    onRequestDelete: ((SwimSession) -> Unit)?,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingSession != null

    var useTimerMode by remember { mutableStateOf(false) }
    var selectedDateKey by remember(editingSession, presetDateKey) {
        mutableIntStateOf(editingSession?.dateKey ?: presetDateKey)
    }
    var stroke by remember(editingSession) {
        mutableStateOf(editingSession?.stroke ?: SwimStroke.FREESTYLE)
    }
    var poolType by remember(editingSession, defaultPoolType) {
        mutableStateOf(editingSession?.poolType ?: defaultPoolType)
    }
    var distanceText by remember(editingSession) {
        mutableStateOf((editingSession?.distanceMeters ?: 1000).toString())
    }
    var durationText by remember(editingSession) {
        mutableStateOf((editingSession?.durationMinutes ?: 30).toString())
    }
    var mood by remember(editingSession) {
        mutableStateOf(editingSession?.mood ?: SwimMood.GREAT)
    }
    var note by remember(editingSession) {
        mutableStateOf(editingSession?.note ?: "")
    }
    var distanceError by remember { mutableStateOf(false) }
    var durationError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val distanceVal = distanceText.toIntOrNull() ?: 0
    val durationVal = durationText.toIntOrNull() ?: 0
    val livePaceSeconds = if (distanceVal > 0 && durationVal > 0) {
        ((durationVal * 60.0) / (distanceVal / 100.0)).roundToInt()
    } else {
        0
    }
    val liveCalories = if (durationVal > 0) {
        (durationVal * stroke.kcalPerMinute).roundToInt()
    } else {
        0
    }
    val lapStep = (poolType.lengthMeters ?: 50) * 2
    val lapsPreview = poolType.lengthMeters?.let { len ->
        if (distanceVal > 0) (distanceVal / len).coerceAtLeast(1) else 0
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.editor_edit_title)
                    } else {
                        stringResource(R.string.editor_new_title)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (isEditing && onRequestDelete != null) {
                    TextButton(
                        onClick = { onRequestDelete(editingSession) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.testTag("editor_delete_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.action_delete))
                    }
                }
            }

            if (!isEditing) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !useTimerMode,
                        onClick = { useTimerMode = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("editor_mode_quick"),
                    ) {
                        Text(stringResource(R.string.editor_mode_quick))
                    }
                    SegmentedButton(
                        selected = useTimerMode,
                        onClick = { useTimerMode = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("editor_mode_timer"),
                    ) {
                        Text(stringResource(R.string.editor_mode_timer))
                    }
                }
            }

            // Live Timer Section
            AnimatedVisibility(visible = useTimerMode && !isEditing) {
                LiveSwimTimerCard(
                    elapsedSeconds = timerElapsedSeconds,
                    isRunning = timerRunning,
                    onToggle = onToggleTimer,
                    onReset = onResetTimer,
                    onApplyDuration = { mins ->
                        durationText = mins.toString()
                        durationError = false
                        useTimerMode = false
                    },
                )
            }

            // Date selector
            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_date_button"),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = stringResource(R.string.cd_select_date),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.editor_date_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = SwimDateUtils.formatFullDateChinese(selectedDateKey),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Stroke selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_stroke_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SwimStroke.entries.forEach { option ->
                        FilterChip(
                            selected = stroke == option,
                            onClick = { stroke = option },
                            label = { Text(option.displayName) },
                            modifier = Modifier.testTag("editor_stroke_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            // Pool selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_pool_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PoolType.entries.forEach { option ->
                        FilterChip(
                            selected = poolType == option,
                            onClick = { poolType = option },
                            label = { Text(option.displayName) },
                            modifier = Modifier.testTag("editor_pool_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            // Distance section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.editor_distance_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (lapsPreview != null && lapsPreview > 0) {
                        Text(
                            text = stringResource(R.string.editor_laps_format, lapsPreview),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(500, 1000, 1500, 2000).forEach { preset ->
                        FilterChip(
                            selected = distanceVal == preset,
                            onClick = {
                                distanceText = preset.toString()
                                distanceError = false
                            },
                            label = { Text("${preset}m") },
                            modifier = Modifier.testTag("distance_preset_$preset"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = (distanceVal - lapStep).coerceAtLeast(50)
                            distanceText = next.toString()
                            distanceError = false
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("distance_minus_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = stringResource(R.string.cd_decrease_laps),
                        )
                    }

                    OutlinedTextField(
                        value = distanceText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(5)
                            distanceText = filtered
                            distanceError = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("distance_input"),
                        singleLine = true,
                        isError = distanceError,
                        supportingText = if (distanceError) {
                            { Text(stringResource(R.string.editor_validation_distance)) }
                        } else {
                            null
                        },
                        suffix = { Text("米") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = (distanceVal + lapStep).coerceAtMost(50000)
                            distanceText = next.toString()
                            distanceError = false
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("distance_plus_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_increase_laps),
                        )
                    }
                }
            }

            // Duration section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_duration_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(20, 30, 45, 60).forEach { mins ->
                        FilterChip(
                            selected = durationVal == mins,
                            onClick = {
                                durationText = mins.toString()
                                durationError = false
                            },
                            label = { Text("${mins} 分钟") },
                            modifier = Modifier.testTag("duration_preset_$mins"),
                        )
                    }
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }.take(4)
                        durationText = filtered
                        durationError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duration_input"),
                    singleLine = true,
                    isError = durationError,
                    supportingText = if (durationError) {
                        { Text(stringResource(R.string.editor_validation_duration)) }
                    } else {
                        null
                    },
                    suffix = { Text("分钟") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            // Live Pace & Calorie preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.editor_preview_pace),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${formatPace(livePaceSeconds)}/100m",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.editor_preview_calories),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "$liveCalories 千卡",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Mood selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_mood_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SwimMood.entries.forEach { option ->
                        FilterChip(
                            selected = mood == option,
                            onClick = { mood = option },
                            label = { Text(option.displayName) },
                            modifier = Modifier.testTag("editor_mood_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            // Optional note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(140) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_note_input"),
                label = { Text(stringResource(R.string.editor_note_label)) },
                placeholder = { Text(stringResource(R.string.editor_note_placeholder)) },
                minLines = 2,
                maxLines = 3,
            )

            // Save button
            Button(
                onClick = {
                    val validDist = distanceVal > 0
                    val validDur = durationVal > 0
                    distanceError = !validDist
                    durationError = !validDur
                    if (validDist && validDur) {
                        onSave(
                            editingSession?.id,
                            selectedDateKey,
                            distanceVal,
                            durationVal,
                            stroke,
                            poolType,
                            mood,
                            note,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("editor_save_button"),
                shape = RoundedCornerShape(999.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.editor_save_changes)
                    } else {
                        stringResource(R.string.editor_save_checkin)
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = SwimDateUtils.toUtcMillis(selectedDateKey),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateKey = SwimDateUtils.fromUtcMillis(millis)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun LiveSwimTimerCard(
    elapsedSeconds: Int,
    isRunning: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onApplyDuration: (Int) -> Unit,
) {
    val hours = elapsedSeconds / 3600
    val mins = (elapsedSeconds % 3600) / 60
    val secs = elapsedSeconds % 60
    val formatted = if (hours > 0) {
        "%d:%02d:%02d".format(hours, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_timer_card"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.timer_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = formatted,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_toggle_button"),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isRunning) {
                            stringResource(R.string.timer_pause)
                        } else {
                            stringResource(R.string.timer_start)
                        },
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    enabled = elapsedSeconds > 0,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_reset_button"),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.timer_reset),
                        modifier = Modifier.size(18.dp),
                    )
                }

                FilledTonalButton(
                    onClick = {
                        val appliedMinutes = ((elapsedSeconds + 30) / 60).coerceAtLeast(1)
                        onApplyDuration(appliedMinutes)
                    },
                    enabled = elapsedSeconds > 0,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("timer_apply_button"),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(text = stringResource(R.string.timer_apply))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyGoalDialog(
    currentGoalMeters: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var goalText by remember(currentGoalMeters) { mutableStateOf(currentGoalMeters.toString()) }
    val parsedGoal = goalText.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.goal_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(5000, 10000, 15000, 20000, 30000).forEach { preset ->
                        FilterChip(
                            selected = parsedGoal == preset,
                            onClick = { goalText = preset.toString() },
                            label = { Text("${preset / 1000} km") },
                            modifier = Modifier.testTag("goal_preset_$preset"),
                        )
                    }
                }
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { input -> goalText = input.filter { it.isDigit() }.take(6) },
                    label = { Text(stringResource(R.string.goal_dialog_custom_label)) },
                    suffix = { Text("米") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_custom_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsedGoal >= 500) onConfirm(parsedGoal) },
                enabled = parsedGoal >= 500,
                modifier = Modifier.testTag("goal_confirm_button"),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun DeleteSessionDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_dialog_title)) },
        text = { Text(stringResource(R.string.delete_dialog_message)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("delete_confirm_button"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
