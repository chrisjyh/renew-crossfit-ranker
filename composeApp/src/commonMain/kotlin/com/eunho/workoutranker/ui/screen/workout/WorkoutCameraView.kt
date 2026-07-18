package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.pose.PoseFrameFeedback

/**
 * 플랫폼별 카메라 프리뷰 + 모션 인식 뷰
 * android: CameraX + MediaPipe / ios: 미지원 안내
 * 매 프레임 감지 결과(진행도/단계/rep 완성)와 스켈레톤 좌표를 onPoseFrame으로 전달
 * */
@Composable
expect fun WorkoutCameraView(
    exerciseType: ExerciseType,
    onPoseFrame: (PoseFrameFeedback) -> Unit,
    modifier: Modifier,
)
