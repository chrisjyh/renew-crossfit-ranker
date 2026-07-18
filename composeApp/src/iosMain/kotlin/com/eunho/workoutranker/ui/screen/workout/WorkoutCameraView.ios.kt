package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.pose.PoseFrameFeedback
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.camera_not_supported
import org.jetbrains.compose.resources.stringResource

/**
 * iOS는 카메라 모션 인식 미지원 — 안내만 표기
 * (CameraCapability(false)로 운동 탭에서 진입이 차단되므로 실제로는 도달하지 않음)
 * */
@Composable
actual fun WorkoutCameraView(
    exerciseType: ExerciseType,
    onPoseFrame: (PoseFrameFeedback) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(Res.string.camera_not_supported),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
    }
}
