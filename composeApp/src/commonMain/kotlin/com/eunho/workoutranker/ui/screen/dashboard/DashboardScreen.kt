package com.eunho.workoutranker.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.MeasurementMode
import com.eunho.workoutranker.domain.model.WorkoutSession
import com.eunho.workoutranker.presentation.dashboard.DashboardViewModel
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.dashboard_best_hold
import com.eunho.workoutranker.resources.dashboard_best_reps
import com.eunho.workoutranker.resources.dashboard_empty
import com.eunho.workoutranker.resources.dashboard_last_workout
import com.eunho.workoutranker.resources.dashboard_recent_title
import com.eunho.workoutranker.resources.dashboard_total_hold
import com.eunho.workoutranker.resources.dashboard_total_reps
import com.eunho.workoutranker.resources.goal_label
import com.eunho.workoutranker.resources.title_dashboard
import com.eunho.workoutranker.ui.component.formatDuration
import com.eunho.workoutranker.ui.component.formatExerciseValue
import com.eunho.workoutranker.ui.component.labelRes
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 대시보드 — 종목별 요약 카드(가로 스크롤) + 최근 운동 리스트
 * */
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = stringResource(Res.string.title_dashboard),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        // 종목별 요약 카드 (가로 스크롤)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            items(state.summaries, key = { it.type }) { summary ->
                ExerciseSummaryCard(summary = summary, goal = state.goals[summary.type])
            }
        }

        Text(
            text = stringResource(Res.string.dashboard_recent_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        if (state.recentSessions.isEmpty()) {
            Text(
                text = stringResource(Res.string.dashboard_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) {
                items(state.recentSessions, key = { it.id }) { session ->
                    SessionListItem(session = session)
                }
            }
        }
    }
}

/**
 * 종목 요약 카드 — 총/최고 (모드별 라벨·표기) + 마지막 운동일
 * */
@Composable
private fun ExerciseSummaryCard(
    summary: ExerciseSummary,
    goal: Int?,
    modifier: Modifier = Modifier
) {
    val isHold = summary.type.mode == MeasurementMode.HOLD
    Card(modifier = modifier.width(260.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(summary.type.labelRes()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (goal != null) {
                    Text(
                        text = "${stringResource(Res.string.goal_label)} ${formatExerciseValue(summary.type, goal.toLong())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryValue(
                    label = stringResource(
                        if (isHold) Res.string.dashboard_total_hold else Res.string.dashboard_total_reps
                    ),
                    value = if (isHold) formatDuration(summary.totalReps) else "${summary.totalReps}"
                )
                SummaryValue(
                    label = stringResource(
                        if (isHold) Res.string.dashboard_best_hold else Res.string.dashboard_best_reps
                    ),
                    value = if (isHold) formatDuration(summary.bestReps.toLong()) else "${summary.bestReps}"
                )
                SummaryValue(
                    label = stringResource(Res.string.dashboard_last_workout),
                    // "yyyy-MM-dd HH:mm:ss" -> 날짜만
                    value = summary.lastWorkoutDate?.take(10) ?: "-"
                )
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 최근 세션 아이템 — 날짜 / 종목 / 측정값 / 세션 시간
 * */
@Composable
private fun SessionListItem(
    session: WorkoutSession,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(session.exerciseType.labelRes()),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = session.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatExerciseValue(session.exerciseType, session.reps.toLong()),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(end = 16.dp)
            )
            Text(
                text = formatDuration(session.durationSeconds),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider()
    }
}
