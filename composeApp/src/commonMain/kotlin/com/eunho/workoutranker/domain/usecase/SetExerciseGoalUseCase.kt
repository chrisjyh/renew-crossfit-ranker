package com.eunho.workoutranker.domain.usecase

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.repository.WorkoutRepository

/**
 * 종목별 목표 저장 — null이면 삭제
 * */
class SetExerciseGoalUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke(type: ExerciseType, target: Int?) = repository.setGoal(type, target)
}
