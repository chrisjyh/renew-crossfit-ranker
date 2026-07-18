package com.eunho.workoutranker.pose

/**
 * 정규화 이미지 좌표(0..1) 상의 관절 위치 — y는 아래로 갈수록 증가
 * */
data class PosePoint(
    val x: Float,
    val y: Float,
)

/**
 * rep 감지에 사용하는 관절 — 좌/우 양측 (한쪽이 가려져도 반대쪽으로 감지)
 * */
enum class BodyPoint {
    NOSE,
    LEFT_SHOULDER,
    LEFT_ELBOW,
    LEFT_WRIST,
    LEFT_HIP,
    LEFT_KNEE,
    LEFT_ANKLE,
    RIGHT_SHOULDER,
    RIGHT_ELBOW,
    RIGHT_WRIST,
    RIGHT_HIP,
    RIGHT_KNEE,
    RIGHT_ANKLE,
}

/**
 * 한 프레임의 포즈 — 신뢰도(visibility)가 낮은 관절은 맵에 포함하지 않음
 * */
data class PoseFrame(
    val points: Map<BodyPoint, PosePoint>,
)
