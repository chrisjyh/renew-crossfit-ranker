package com.eunho.workoutranker.domain.usecase

import com.eunho.workoutranker.domain.model.WorkoutSession
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow

/**
 * 대시보드 최근 세션 리스트
 * */
class GetRecentSessionsUseCase(private val repository: WorkoutRepository) {
    operator fun invoke(): Flow<List<WorkoutSession>> = repository.recentSessions()
}
