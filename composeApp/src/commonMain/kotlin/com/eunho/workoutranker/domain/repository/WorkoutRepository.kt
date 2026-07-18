package com.eunho.workoutranker.domain.repository

import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

/**
 * 운동 세션 repository
 * */
interface WorkoutRepository {
    fun recentSessions(limit: Long = 20): Flow<List<WorkoutSession>>

    /**
     * 종목별 집계 (운동한 종목만 반환 — 전 종목 패딩은 usecase에서)
     * */
    fun summaries(): Flow<List<ExerciseSummary>>

    suspend fun addSession(session: NewWorkoutSession)

    /**
     * 종목별 목표 (REPS: 횟수 / HOLD: 초)
     * */
    fun goals(): Flow<Map<ExerciseType, Int>>

    /**
     * 목표 저장 — null이면 삭제
     * */
    suspend fun setGoal(type: ExerciseType, target: Int?)
}
