package com.eunho.workoutranker.domain.usecase

import com.eunho.workoutranker.domain.model.ExerciseSummary
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 대시보드 종목별 요약
 * 운동 기록이 없는 종목도 빈 요약으로 채워 전 종목 카드가 항상 표시되게 함
 * */
class GetExerciseSummariesUseCase(private val repository: WorkoutRepository) {
    operator fun invoke(): Flow<List<ExerciseSummary>> =
        repository.summaries().map { summaries ->
            val byType = summaries.associateBy { it.type }
            ExerciseType.entries.map { type ->
                byType[type] ?: ExerciseSummary(
                    type = type,
                    totalReps = 0,
                    bestReps = 0,
                    lastWorkoutDate = null,
                )
            }
        }
}
