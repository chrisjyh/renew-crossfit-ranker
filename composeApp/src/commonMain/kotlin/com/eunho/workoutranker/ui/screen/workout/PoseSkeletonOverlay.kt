package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.eunho.workoutranker.pose.BodyPoint
import com.eunho.workoutranker.pose.PoseFrame
import kotlin.math.max

// 뼈대 연결 (양 끝 관절이 모두 감지된 경우에만 그림)
private val bones = listOf(
    BodyPoint.LEFT_SHOULDER to BodyPoint.RIGHT_SHOULDER,
    BodyPoint.LEFT_HIP to BodyPoint.RIGHT_HIP,
    BodyPoint.LEFT_SHOULDER to BodyPoint.LEFT_ELBOW,
    BodyPoint.LEFT_ELBOW to BodyPoint.LEFT_WRIST,
    BodyPoint.RIGHT_SHOULDER to BodyPoint.RIGHT_ELBOW,
    BodyPoint.RIGHT_ELBOW to BodyPoint.RIGHT_WRIST,
    BodyPoint.LEFT_SHOULDER to BodyPoint.LEFT_HIP,
    BodyPoint.RIGHT_SHOULDER to BodyPoint.RIGHT_HIP,
    BodyPoint.LEFT_HIP to BodyPoint.LEFT_KNEE,
    BodyPoint.LEFT_KNEE to BodyPoint.LEFT_ANKLE,
    BodyPoint.RIGHT_HIP to BodyPoint.RIGHT_KNEE,
    BodyPoint.RIGHT_KNEE to BodyPoint.RIGHT_ANKLE,
)

/**
 * 감지된 관절을 점으로 찍고 뼈대 선으로 연결하는 오버레이
 *
 * 좌표 매핑: PreviewView 기본 FILL_CENTER(센터 크롭)와 동일하게
 * 분석 이미지(imageAspectRatio)를 뷰를 덮도록 확대·중앙 정렬한 뒤 정규화 좌표를 투영
 * */
@Composable
fun PoseSkeletonOverlay(
    frame: PoseFrame?,
    imageAspectRatio: Float,
    isMirrored: Boolean,
    modifier: Modifier = Modifier,
) {
    val boneColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
    val jointColor = Color.White

    Canvas(modifier = modifier) {
        if (frame == null || frame.points.isEmpty()) return@Canvas

        // FILL_CENTER: 이미지가 뷰를 덮도록 확대 후 중앙 정렬
        val viewW = size.width
        val viewH = size.height
        val imageW = imageAspectRatio
        val imageH = 1f
        val scale = max(viewW / imageW, viewH / imageH)
        val drawW = imageW * scale
        val drawH = imageH * scale
        val offsetX = (viewW - drawW) / 2f
        val offsetY = (viewH - drawH) / 2f

        fun toCanvas(point: com.eunho.workoutranker.pose.PosePoint): Offset {
            val x = if (isMirrored) 1f - point.x else point.x
            return Offset(offsetX + x * drawW, offsetY + point.y * drawH)
        }

        val strokeWidth = 3.dp.toPx()
        val jointRadius = 5.dp.toPx()

        bones.forEach { (from, to) ->
            val p1 = frame.points[from] ?: return@forEach
            val p2 = frame.points[to] ?: return@forEach
            drawLine(
                color = boneColor,
                start = toCanvas(p1),
                end = toCanvas(p2),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
        frame.points.values.forEach { point ->
            drawCircle(
                color = jointColor,
                radius = jointRadius,
                center = toCanvas(point),
            )
        }
    }
}
