package com.eunho.workoutranker.domain.usecase

import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.repository.WorkoutRepository

/**
 * 운동 세션 저장
 * */
class AddWorkoutSessionUseCase(private val repository: WorkoutRepository) {
    suspend operator fun invoke(session: NewWorkoutSession) = repository.addSession(session)
}
