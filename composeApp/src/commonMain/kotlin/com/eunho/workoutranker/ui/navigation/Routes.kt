package com.eunho.workoutranker.ui.navigation

import com.eunho.workoutranker.domain.model.ExerciseType

/**
 * 네비게이션 라우트
 * */
object Routes {
    const val DASHBOARD = "dashboard"
    const val WORKOUT = "workout"
    const val WORKOUT_CAMERA = "workout_camera/{exerciseType}"
    const val MYPAGE = "mypage"

    fun workoutCamera(type: ExerciseType) = "workout_camera/${type.name}"
}
