package com.eunho.workoutranker.domain.model

/**
 * 측정 방식 — REPS: 횟수 카운팅 / HOLD: 유지시간(초) 측정
 * */
enum class MeasurementMode {
    REPS,
    HOLD,
}

/**
 * 모션 인식 지원 운동 종목
 * 종목 추가 시: entry 추가 + pose/Detectors.kt의 repDetectorFor + 문자열 리소스 매핑
 * (HOLD 모드는 WorkoutSession.reps에 유지 초를 저장)
 * */
enum class ExerciseType(val mode: MeasurementMode) {
    SQUAT(MeasurementMode.REPS),
    PUSH_UP(MeasurementMode.REPS),
    PULL_UP(MeasurementMode.REPS),
    LUNGE(MeasurementMode.REPS),
    PLANK(MeasurementMode.HOLD),
}

/**
 * 완료된 운동 세션
 * */
data class WorkoutSession(
    val id: Long,
    val exerciseType: ExerciseType,
    val reps: Int,
    val durationSeconds: Long,
    val date: String,
)

/**
 * 저장할 신규 세션
 * */
data class NewWorkoutSession(
    val exerciseType: ExerciseType,
    val reps: Int,
    val durationSeconds: Long,
)

/**
 * 대시보드 종목별 요약
 * */
data class ExerciseSummary(
    val type: ExerciseType,
    val totalReps: Long,
    val bestReps: Int,
    val lastWorkoutDate: String?,
)
