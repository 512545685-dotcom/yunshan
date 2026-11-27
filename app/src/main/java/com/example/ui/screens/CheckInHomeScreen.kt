package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SwimDateUtils
import com.example.data.SwimSession
import com.example.data.formatDistanceCompact
import com.example.ui.SwimUiState
import com.example.ui.WeekDayCheckIn
import com.example.ui.components.AquaticProgressBar
import com.example.ui.components.SwimSessionCard
import com.example.ui.theme.LocalSwimColors
import kotlin.math.roundToInt

@Composable
fun CheckInHomeScreen(
    state: SwimUiState,
    onCheckInClick: () -> Unit,
    onDayCheckInClick: (Int) -> Unit,
    onEditGoalClick: () -> Unit,
    onViewAllCalendarClick: () -> Unit,
    onSessionClick: (SwimSession) -> Unit,
    onSessionDeleteClick: (SwimSession) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val recentSessions = state.sessions.take(5)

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
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero_card") {
                AquaticHeroCard(
                    todayKey = state.todayKey,
                    todayCheckedIn = state.todayCheckedIn,
                    todayMeters = state.todayMeters,
                    currentStreakDays = state.currentStreakDays,
                    onCheckInClick = onCheckInClick,
                )
            }

            item(key = "monthly_goal_card") {
                MonthlyGoalCard(
                    completedMeters = state.thisMonthMeters,
                    goalMeters = state.preferences.monthlyGoalMeters,
                    progressFraction = state.monthlyProgressFraction,
                    sessionsCount = state.thisMonthSessions,
                    onEditGoalClick = onEditGoalClick,
                )
            }

            item(key = "week_ribbon_card") {
                WeekCheckInCard(
                    weekDays = state.weekDays,
                    checkedCount = state.weekCheckedDaysCount,
                    onDayClick = onDayCheckInClick,
                )
            }

            item(key = "recent_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.recent_records_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (state.sessions.isNotEmpty()) {
                        TextButton(
                            onClick = onViewAllCalendarClick,
                            modifier = Modifier.testTag("view_all_records_button"),
                        ) {
                            Text(text = stringResource(R.string.view_all_in_calendar))
                        }
                    }
                }
            }

            if (recentSessions.isEmpty()) {
                item(key = "empty_state") {
                    EmptySwimStateCard(onStartCheckIn = onCheckInClick)
                }
            } else {
                items(
                    items = recentSessions,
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
private fun AquaticHeroCard(
    todayKey: Int,
    todayCheckedIn: Boolean,
    todayMeters: Int,
    currentStreakDays: Int,
    onCheckInClick: () -> Unit,
) {
    val swimColors = LocalSwimColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_checkin_card"),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_pool_hero),
                contentDescription = stringResource(R.string.cd_pool_hero),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                swimColors.heroScrimTop,
                                swimColors.heroScrimBottom,
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Waves,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = SwimDateUtils.formatDateChinese(todayKey),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        color = swimColors.streakAccent,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (currentStreakDays > 0) {
                                    stringResource(R.string.streak_days_format, currentStreakDays)
                                } else {
                                    stringResource(R.string.streak_start_hint)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (todayCheckedIn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = swimColors.success,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle_done),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                        }
                        Text(
                            text = "今日累计 ${todayMeters} 米",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.hero_subtitle_ready),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }

                Button(
                    onClick = onCheckInClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_checkin_button"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (todayCheckedIn) {
                            stringResource(R.string.action_log_another)
                        } else {
                            stringResource(R.string.action_check_in_now)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyGoalCard(
    completedMeters: Int,
    goalMeters: Int,
    progressFraction: Float,
    sessionsCount: Int,
    onEditGoalClick: () -> Unit,
) {
    val percent = (progressFraction * 100f).roundToInt()
    val remaining = (goalMeters - completedMeters).coerceAtLeast(0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_goal_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.monthly_goal_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.monthly_sessions_format, sessionsCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(
                    onClick = onEditGoalClick,
                    modifier = Modifier.testTag("edit_goal_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.monthly_goal_edit))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = stringResource(
                        R.string.monthly_goal_completed_format,
                        formatDistanceCompact(completedMeters),
                        formatDistanceCompact(goalMeters),
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            AquaticProgressBar(progress = progressFraction)

            Text(
                text = if (remaining == 0) {
                    stringResource(R.string.monthly_goal_achieved)
                } else {
                    stringResource(
                        R.string.monthly_goal_remaining_format,
                        formatDistanceCompact(remaining),
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (remaining == 0) {
                    LocalSwimColors.current.success
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun WeekCheckInCard(
    weekDays: List<WeekDayCheckIn>,
    checkedCount: Int,
    onDayClick: (Int) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("week_checkin_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.week_checkin_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = stringResource(R.string.week_days_done_format, checkedCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                weekDays.forEach { day ->
                    WeekDayBubble(
                        day = day,
                        onClick = { onDayClick(day.dateKey) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekDayBubble(
    day: WeekDayCheckIn,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        day.isCheckedIn -> MaterialTheme.colorScheme.primary
        day.isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val contentColor = when {
        day.isCheckedIn -> MaterialTheme.colorScheme.onPrimary
        day.isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = if (day.isToday && !day.isCheckedIn) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("week_day_${day.dateKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = day.weekdayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
        )
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = bgColor,
            border = border,
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (day.isCheckedIn) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = stringResource(R.string.today_checked_badge),
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = "${day.dayNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
        Text(
            text = if (day.totalMeters > 0) "${day.totalMeters}m" else "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun EmptySwimStateCard(
    onStartCheckIn: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_swim_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_swim),
                contentDescription = stringResource(R.string.cd_empty_swim),
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(168.dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop,
            )
            Text(
                text = stringResource(R.string.empty_swim_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.empty_swim_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onStartCheckIn,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_state_checkin_button"),
                shape = RoundedCornerShape(999.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.empty_swim_cta))
            }
        }
    }
}
