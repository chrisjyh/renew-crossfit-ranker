package com.eunho.workoutranker.domain.usecase

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow

/**
 * 종목별 목표 조회 (REPS: 횟수 / HOLD: 초)
 * */
class GetExerciseGoalsUseCase(private val repository: WorkoutRepository) {
    operator fun invoke(): Flow<Map<ExerciseType, Int>> = repository.goals()
}
