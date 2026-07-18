package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.MeasurementMode
import com.eunho.workoutranker.presentation.workout.WorkoutEffect
import com.eunho.workoutranker.presentation.workout.WorkoutIntent
import com.eunho.workoutranker.presentation.workout.WorkoutViewModel
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.btn_cancel
import com.eunho.workoutranker.resources.btn_delete
import com.eunho.workoutranker.resources.btn_save
import com.eunho.workoutranker.resources.btn_start_workout
import com.eunho.workoutranker.resources.camera_not_supported
import com.eunho.workoutranker.resources.goal_dialog_title
import com.eunho.workoutranker.resources.goal_hint_reps
import com.eunho.workoutranker.resources.goal_hint_seconds
import com.eunho.workoutranker.resources.goal_label
import com.eunho.workoutranker.resources.goal_none
import com.eunho.workoutranker.resources.title_workout
import com.eunho.workoutranker.ui.component.formatExerciseValue
import com.eunho.workoutranker.ui.component.labelRes
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 운동 탭 — 종목 선택/목표 설정 후 카메라 측정 시작
 * */
@Composable
fun WorkoutScreen(
    snackbarHostState: SnackbarHostState,
    onStartExercise: (ExerciseType) -> Unit,
    viewModel: WorkoutViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is WorkoutEffect.NavigateToCamera -> onStartExercise(effect.type)
                WorkoutEffect.ShowNotSupported ->
                    snackbarHostState.showSnackbar(getString(Res.string.camera_not_supported))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.title_workout),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        ExerciseType.entries.forEach { type ->
            ExerciseCard(
                type = type,
                goal = state.goals[type],
                onStart = { viewModel.onIntent(WorkoutIntent.SelectExercise(type)) },
                onEditGoal = { viewModel.onIntent(WorkoutIntent.OpenGoalDialog(type)) }
            )
        }
    }

    state.editingGoalFor?.let { type ->
        GoalDialog(
            type = type,
            currentGoal = state.goals[type],
            onSave = { viewModel.onIntent(WorkoutIntent.SaveGoal(type, it)) },
            onDismiss = { viewModel.onIntent(WorkoutIntent.DismissGoalDialog) }
        )
    }
}

/**
 * 종목 선택 카드 — 본문 클릭 시 목표 설정
 * */
@Composable
private fun ExerciseCard(
    type: ExerciseType,
    goal: Int?,
    onStart: () -> Unit,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEditGoal)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(type.labelRes()),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (goal != null) {
                        "${stringResource(Res.string.goal_label)} ${formatExerciseValue(type, goal.toLong())}"
                    } else {
                        stringResource(Res.string.goal_none)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (goal != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Button(onClick = onStart) {
                Text(text = stringResource(Res.string.btn_start_workout))
            }
        }
    }
}

/**
 * 목표 설정 다이얼로그 — 숫자 입력 + 저장/삭제
 * */
@Composable
private fun GoalDialog(
    type: ExerciseType,
    currentGoal: Int?,
    onSave: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(currentGoal?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "${stringResource(type.labelRes())} ${stringResource(Res.string.goal_dialog_title)}")
        },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { ch -> ch.isDigit() } },
                label = {
                    Text(
                        stringResource(
                            when (type.mode) {
                                MeasurementMode.REPS -> Res.string.goal_hint_reps
                                MeasurementMode.HOLD -> Res.string.goal_hint_seconds
                            }
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val target = input.toIntOrNull()?.takeIf { it > 0 }
                    if (target != null) onSave(target)
                }
            ) {
                Text(text = stringResource(Res.string.btn_save))
            }
        },
        dismissButton = {
            Row {
                if (currentGoal != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text(text = stringResource(Res.string.btn_delete))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.btn_cancel))
                }
            }
        }
    )
}
