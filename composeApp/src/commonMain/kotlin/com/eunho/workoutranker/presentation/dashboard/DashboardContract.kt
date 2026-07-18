package com.eunho.workoutranker.presentation.dashboard

import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.WorkoutSession
import com.eunho.workoutranker.presentation.mvi.SideEffect
import com.eunho.workoutranker.presentation.mvi.UiIntent
import com.eunho.workoutranker.presentation.mvi.UiState

data class DashboardState(
    val summaries: List<ExerciseSummary> = emptyList(),
    val recentSessions: List<WorkoutSession> = emptyList(),
    /** 종목별 목표 (REPS: 횟수 / HOLD: 초) */
    val goals: Map<ExerciseType, Int> = emptyMap(),
) : UiState

sealed interface DashboardIntent : UiIntent

sealed interface DashboardEffect : SideEffect
