package com.eunho.workoutranker.data.repository

import com.eunho.workoutranker.common.getCurrentDateTimeAsString
import com.eunho.workoutranker.data.local.WorkoutLocalDataSource
import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.model.WorkoutSession
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow

/**
 * 운동 세션 repository 구현
 * */
class WorkoutRepositoryImpl(
    private val local: WorkoutLocalDataSource,
) : WorkoutRepository {

    override fun recentSessions(limit: Long): Flow<List<WorkoutSession>> =
        local.recentSessions(limit)

    override fun summaries(): Flow<List<ExerciseSummary>> = local.summaries()

    override suspend fun addSession(session: NewWorkoutSession) =
        local.insertSession(session, getCurrentDateTimeAsString())

    override fun goals(): Flow<Map<ExerciseType, Int>> = local.goals()

    override suspend fun setGoal(type: ExerciseType, target: Int?) = local.setGoal(type, target)
}
