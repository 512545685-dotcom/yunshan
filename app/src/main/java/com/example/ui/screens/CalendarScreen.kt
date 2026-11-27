package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SwimDateUtils
import com.example.data.SwimSession
import com.example.data.SwimStroke
import com.example.data.SwimYearMonth
import com.example.ui.SwimUiState
import com.example.ui.components.SwimSessionCard
import com.example.ui.theme.LocalSwimColors

@Composable
fun CalendarScreen(
    state: SwimUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Int?) -> Unit,
    onSelectStroke: (SwimStroke?) -> Unit,
    onAddForDate: (Int) -> Unit,
    onSessionClick: (SwimSession) -> Unit,
    onSessionDeleteClick: (SwimSession) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "calendar_title") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.calendar_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (state.selectedCalendarDay != null) {
                        TextButton(
                            onClick = { onSelectDay(null) },
                            modifier = Modifier.testTag("calendar_clear_day_button"),
                        ) {
                            Text(text = stringResource(R.string.calendar_show_all_month))
                        }
                    }
                }
            }

            item(key = "calendar_grid_card") {
                MonthCalendarCard(
                    yearMonth = state.calendarMonth,
                    todayKey = state.todayKey,
                    selectedDay = state.selectedCalendarDay,
                    dayDistances = state.calendarDayDistances,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onDayClick = { dayKey -> onSelectDay(dayKey) },
                )
            }

            item(key = "stroke_filter_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "all_strokes") {
                        FilterChip(
                            selected = state.selectedStrokeFilter == null,
                            onClick = { onSelectStroke(null) },
                            label = { Text(stringResource(R.string.filter_all_strokes)) },
                            modifier = Modifier.testTag("filter_stroke_all"),
                        )
                    }
                    items(SwimStroke.entries, key = { it.name }) { stroke ->
                        FilterChip(
                            selected = state.selectedStrokeFilter == stroke,
                            onClick = {
                                onSelectStroke(if (state.selectedStrokeFilter == stroke) null else stroke)
                            },
                            label = { Text(stroke.displayName) },
                            modifier = Modifier.testTag("filter_stroke_${stroke.name.lowercase()}"),
                        )
                    }
                }
            }

            item(key = "records_subheader") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val headerText = if (state.selectedCalendarDay != null) {
                        stringResource(
                            R.string.calendar_selected_day_format,
                            SwimDateUtils.formatDateChinese(state.selectedCalendarDay),
                        )
                    } else {
                        stringResource(
                            R.string.calendar_month_records_format,
                            state.calendarMonth.formatChinese(),
                            state.filteredCalendarSessions.size,
                        )
                    }
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (state.selectedCalendarDay != null) {
                        TextButton(
                            onClick = { onAddForDate(state.selectedCalendarDay) },
                            modifier = Modifier.testTag("calendar_backfill_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "补记")
                        }
                    }
                }
            }

            if (state.filteredCalendarSessions.isEmpty()) {
                item(key = "calendar_empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventAvailable,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = if (state.selectedCalendarDay != null) {
                                    stringResource(R.string.calendar_empty_day)
                                } else {
                                    stringResource(R.string.calendar_empty_month)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = {
                                    onAddForDate(state.selectedCalendarDay ?: state.todayKey)
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("calendar_empty_add_button"),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = stringResource(R.string.action_check_in_now))
                            }
                        }
                    }
                }
            } else {
                items(
                    items = state.filteredCalendarSessions,
                    key = { it.id },
                ) { session ->
                    SwimSessionCard(
                        session = session,
                        onClick = { onSessionClick(session) },
                        onDeleteClick = { onSessionDeleteClick(session) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCalendarCard(
    yearMonth: SwimYearMonth,
    todayKey: Int,
    selectedDay: Int?,
    dayDistances: Map<Int, Int>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (Int) -> Unit,
) {
    val weekdays = listOf("一", "二", "三", "四", "五", "六", "日")
    val leadingBlanks = SwimDateUtils.leadingEmptyCells(yearMonth)
    val totalDays = SwimDateUtils.daysInMonth(yearMonth)
    val totalCells = ((leadingBlanks + totalDays + 6) / 7) * 7
    val rows = totalCells / 7
    val swimColors = LocalSwimColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("month_calendar_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calendar_prev_month"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.calendar_prev_month),
                    )
                }

                Text(
                    text = yearMonth.formatChinese(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calendar_next_month"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.calendar_next_month),
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - leadingBlanks + 1
                        if (dayNumber in 1..totalDays) {
                            val dateKey = SwimDateUtils.toDateKey(yearMonth.year, yearMonth.month, dayNumber)
                            val meters = dayDistances[dateKey] ?: 0
                            val isSelected = selectedDay == dateKey
                            val isToday = dateKey == todayKey

                            val bgColor = when {
                                isSelected -> swimColors.streakAccent
                                meters >= 1000 -> MaterialTheme.colorScheme.primary
                                meters > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val textColor = when {
                                isSelected -> MaterialTheme.colorScheme.onTertiary
                                meters >= 1000 -> MaterialTheme.colorScheme.onPrimary
                                meters > 0 -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            val border = when {
                                isSelected -> null
                                isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                else -> null
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .clickable { onDayClick(dateKey) }
                                    .testTag("calendar_day_$dateKey"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = CircleShape,
                                    color = bgColor,
                                    border = border,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$dayNumber",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = textColor,
                                            fontWeight = if (meters > 0 || isToday || isSelected) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }

            // Legend strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), label = "<1km")
                Spacer(modifier = Modifier.width(12.dp))
                LegendDot(color = MaterialTheme.colorScheme.primary, label = "≥1km")
                Spacer(modifier = Modifier.width(12.dp))
                LegendDot(color = swimColors.streakAccent, label = "已选")
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = CircleShape,
            color = color,
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
