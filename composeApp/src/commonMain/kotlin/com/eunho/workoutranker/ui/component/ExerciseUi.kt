package com.eunho.workoutranker.ui.component

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.model.MeasurementMode
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.exercise_lunge
import com.eunho.workoutranker.resources.exercise_plank
import com.eunho.workoutranker.resources.exercise_pull_up
import com.eunho.workoutranker.resources.exercise_push_up
import com.eunho.workoutranker.resources.exercise_squat
import com.eunho.workoutranker.resources.workout_guide_go_down
import com.eunho.workoutranker.resources.workout_guide_go_up
import com.eunho.workoutranker.resources.workout_guide_hold_ready
import com.eunho.workoutranker.resources.workout_guide_holding
import com.eunho.workoutranker.resources.workout_guide_pull_down
import com.eunho.workoutranker.resources.workout_guide_pull_up
import org.jetbrains.compose.resources.StringResource

/**
 * 종목 -> 표시 이름 리소스 매핑
 * */
fun ExerciseType.labelRes(): StringResource = when (this) {
    ExerciseType.SQUAT -> Res.string.exercise_squat
    ExerciseType.PUSH_UP -> Res.string.exercise_push_up
    ExerciseType.PULL_UP -> Res.string.exercise_pull_up
    ExerciseType.LUNGE -> Res.string.exercise_lunge
    ExerciseType.PLANK -> Res.string.exercise_plank
}

/**
 * 수축(DOWN) 단계로 유도하는 가이드 문구
 * */
fun ExerciseType.downGuideRes(): StringResource = when (this) {
    ExerciseType.SQUAT, ExerciseType.PUSH_UP, ExerciseType.LUNGE -> Res.string.workout_guide_go_down
    ExerciseType.PULL_UP -> Res.string.workout_guide_pull_up
    ExerciseType.PLANK -> Res.string.workout_guide_hold_ready
}

/**
 * 복귀(UP) 단계로 유도하는 가이드 문구 (플랭크는 유지 응원)
 * */
fun ExerciseType.upGuideRes(): StringResource = when (this) {
    ExerciseType.SQUAT, ExerciseType.PUSH_UP, ExerciseType.LUNGE -> Res.string.workout_guide_go_up
    ExerciseType.PULL_UP -> Res.string.workout_guide_pull_down
    ExerciseType.PLANK -> Res.string.workout_guide_holding
}

/**
 * 측정값 표기 — REPS: "N회" / HOLD: mm:ss
 * */
fun formatExerciseValue(type: ExerciseType, value: Long): String = when (type.mode) {
    MeasurementMode.REPS -> "${value}회"
    MeasurementMode.HOLD -> formatDuration(value)
}

/**
 * 초 -> "mm:ss"
 * */
fun formatDuration(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
