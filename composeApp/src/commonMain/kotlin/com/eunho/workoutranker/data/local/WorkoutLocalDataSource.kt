package com.eunho.workoutranker.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.eunho.workoutranker.db.WorkoutDatabase
import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.model.WorkoutSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * 운동 세션 로컬(SQLDelight) 데이터소스
 * */
class WorkoutLocalDataSource(
    private val database: WorkoutDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) {

    /**
     * 최근 세션 (테이블 변경 시 자동 갱신)
     * */
    fun recentSessions(limit: Long): Flow<List<WorkoutSession>> =
        database.workoutQueries.selectRecentSessions(limit)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.mapNotNull { row ->
                    val type = exerciseTypeOrNull(row.exercise_type) ?: return@mapNotNull null
                    WorkoutSession(
                        id = row.session_id,
                        exerciseType = type,
                        reps = row.reps.toInt(),
                        durationSeconds = row.duration_seconds,
                        date = row.reg_date,
                    )
                }
            }

    /**
     * 종목별 집계
     * */
    fun summaries(): Flow<List<ExerciseSummary>> =
        database.workoutQueries.selectSummaries()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.mapNotNull { row ->
                    val type = exerciseTypeOrNull(row.exercise_type) ?: return@mapNotNull null
                    ExerciseSummary(
                        type = type,
                        totalReps = row.total_reps ?: 0,
                        bestReps = (row.best_reps ?: 0).toInt(),
                        lastWorkoutDate = row.last_date,
                    )
                }
            }

    suspend fun insertSession(session: NewWorkoutSession, regDate: String) {
        withContext(ioDispatcher) {
            database.workoutQueries.insertSession(
                exercise_type = session.exerciseType.name,
                reps = session.reps.toLong(),
                duration_seconds = session.durationSeconds,
                reg_date = regDate,
            )
        }
    }

    /**
     * 종목별 목표 (테이블 변경 시 자동 갱신)
     * */
    fun goals(): Flow<Map<ExerciseType, Int>> =
        database.workoutQueries.selectGoals()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.mapNotNull { row ->
                    val type = exerciseTypeOrNull(row.exercise_type) ?: return@mapNotNull null
                    type to row.target_value.toInt()
                }.toMap()
            }

    suspend fun setGoal(type: ExerciseType, target: Int?) {
        withContext(ioDispatcher) {
            if (target == null) {
                database.workoutQueries.deleteGoal(type.name)
            } else {
                database.workoutQueries.upsertGoal(type.name, target.toLong())
            }
        }
    }

    // 알 수 없는 종목(구버전 데이터 등)은 스킵
    private fun exerciseTypeOrNull(name: String): ExerciseType? =
        ExerciseType.entries.firstOrNull { it.name == name }
}
