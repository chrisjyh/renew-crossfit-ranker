package com.eunho.workoutranker.pose

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.sqrt

/**
 * point2를 꼭짓점으로 하는 관절각 (도 단위)
 * 예: (엉덩이, 무릎, 발목) -> 무릎각. 곧게 편 상태 = 180도
 * */
fun calculateAngle(point1: PosePoint, point2: PosePoint, point3: PosePoint): Double {
    val a = distance(point2.x, point2.y, point3.x, point3.y)
    val b = distance(point1.x, point1.y, point3.x, point3.y)
    val c = distance(point1.x, point1.y, point2.x, point2.y)
    // 코사인 법칙 — 꼭짓점 point2의 대변은 b
    val cos = ((a * a + c * c - b * b) / (2 * a * c)).coerceIn(-1.0, 1.0)
    return acos(cos) * 180.0 / PI
}

/**
 * 지점 사이의 거리
 * */
fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Double {
    return sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1).toDouble())
}

/**
 * 세 관절이 모두 감지된 경우에만 각도 반환
 * */
fun PoseFrame.angleOrNull(a: BodyPoint, vertex: BodyPoint, c: BodyPoint): Double? {
    val p1 = points[a] ?: return null
    val p2 = points[vertex] ?: return null
    val p3 = points[c] ?: return null
    return calculateAngle(p1, p2, p3)
}

/**
 * 좌/우측 관절각을 각각 구해 보이는 쪽(들)의 평균 반환 — 양쪽 다 미감지면 null
 * */
fun PoseFrame.bilateralAngle(
    left: Triple<BodyPoint, BodyPoint, BodyPoint>,
    right: Triple<BodyPoint, BodyPoint, BodyPoint>,
): Double? {
    val leftAngle = angleOrNull(left.first, left.second, left.third)
    val rightAngle = angleOrNull(right.first, right.second, right.third)
    return when {
        leftAngle != null && rightAngle != null -> (leftAngle + rightAngle) / 2.0
        else -> leftAngle ?: rightAngle
    }
}

/**
 * 좌/우측 관절각 중 보이는 쪽(들)의 최소값 — 양쪽 다 미감지면 null
 * (런지처럼 "더 굽은 다리" 기준이 필요한 종목용)
 * */
fun PoseFrame.bilateralMinAngle(
    left: Triple<BodyPoint, BodyPoint, BodyPoint>,
    right: Triple<BodyPoint, BodyPoint, BodyPoint>,
): Double? {
    val leftAngle = angleOrNull(left.first, left.second, left.third)
    val rightAngle = angleOrNull(right.first, right.second, right.third)
    return when {
        leftAngle != null && rightAngle != null -> minOf(leftAngle, rightAngle)
        else -> leftAngle ?: rightAngle
    }
}

/**
 * 좌/우 관절 중 보이는 것(들)의 평균 y (0..1) — 둘 다 없으면 null
 * */
fun PoseFrame.bilateralY(left: BodyPoint, right: BodyPoint): Float? {
    val leftY = points[left]?.y
    val rightY = points[right]?.y
    return when {
        leftY != null && rightY != null -> (leftY + rightY) / 2f
        else -> leftY ?: rightY
    }
}
