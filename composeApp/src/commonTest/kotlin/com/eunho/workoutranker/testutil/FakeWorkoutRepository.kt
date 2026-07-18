package com.eunho.workoutranker.testutil

import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.model.WorkoutSession
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeWorkoutRepository(
    initialSessions: List<WorkoutSession> = emptyList(),
) : WorkoutRepository {

    val sessionsFlow = MutableStateFlow(initialSessions)
    val addedSessions = mutableListOf<NewWorkoutSession>()
    val goalsFlow = MutableStateFlow<Map<ExerciseType, Int>>(emptyMap())
    val setGoalCalls = mutableListOf<Pair<ExerciseType, Int?>>()

    override fun recentSessions(limit: Long): Flow<List<WorkoutSession>> = sessionsFlow

    override fun summaries(): Flow<List<ExerciseSummary>> =
        sessionsFlow.map { sessions ->
            sessions.groupBy { it.exerciseType }.map { (type, list) ->
                ExerciseSummary(
                    type = type,
                    totalReps = list.sumOf { it.reps.toLong() },
                    bestReps = list.maxOf { it.reps },
                    lastWorkoutDate = list.maxOf { it.date },
                )
            }
        }

    override suspend fun addSession(session: NewWorkoutSession) {
        addedSessions += session
    }

    override fun goals(): Flow<Map<ExerciseType, Int>> = goalsFlow

    override suspend fun setGoal(type: ExerciseType, target: Int?) {
        setGoalCalls += type to target
        goalsFlow.value = if (target == null) {
            goalsFlow.value - type
        } else {
            goalsFlow.value + (type to target)
        }
    }
}

fun workoutSession(
    id: Long,
    type: ExerciseType = ExerciseType.SQUAT,
    reps: Int = 10,
    durationSeconds: Long = 60,
    date: String = "2026-07-18 10:00:00",
) = WorkoutSession(
    id = id,
    exerciseType = type,
    reps = reps,
    durationSeconds = durationSeconds,
    date = date,
)
