package com.eunho.workoutranker.presentation.dashboard

import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseSummariesUseCase
import com.eunho.workoutranker.domain.usecase.GetRecentSessionsUseCase
import com.eunho.workoutranker.presentation.mvi.BaseViewModel

/**
 * 대시보드 뷰모델
 * DB 변경 시 flow로 자동 갱신되므로 별도 refresh 인텐트 불필요
 * */
class DashboardViewModel(
    getExerciseSummaries: GetExerciseSummariesUseCase,
    getRecentSessions: GetRecentSessionsUseCase,
    getExerciseGoals: GetExerciseGoalsUseCase,
) : BaseViewModel<DashboardState, DashboardIntent, DashboardEffect>(DashboardState()) {

    init {
        getExerciseSummaries().collectIntoState { copy(summaries = it) }
        getRecentSessions().collectIntoState { copy(recentSessions = it) }
        getExerciseGoals().collectIntoState { copy(goals = it) }
    }

    override fun onIntent(intent: DashboardIntent) = Unit
}
