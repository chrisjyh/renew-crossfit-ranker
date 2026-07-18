package com.eunho.workoutranker.presentation.workout

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.presentation.mvi.SideEffect
import com.eunho.workoutranker.presentation.mvi.UiIntent
import com.eunho.workoutranker.presentation.mvi.UiState

data class WorkoutState(
    val isCameraSupported: Boolean,
    /** 종목별 목표 (REPS: 횟수 / HOLD: 초) */
    val goals: Map<ExerciseType, Int> = emptyMap(),
    /** 목표 설정 다이얼로그가 열린 종목 */
    val editingGoalFor: ExerciseType? = null,
) : UiState

sealed interface WorkoutIntent : UiIntent {
    data class SelectExercise(val type: ExerciseType) : WorkoutIntent
    data class OpenGoalDialog(val type: ExerciseType) : WorkoutIntent
    data object DismissGoalDialog : WorkoutIntent
    data class SaveGoal(val type: ExerciseType, val target: Int?) : WorkoutIntent
}

sealed interface WorkoutEffect : SideEffect {
    data class NavigateToCamera(val type: ExerciseType) : WorkoutEffect
    data object ShowNotSupported : WorkoutEffect
}
