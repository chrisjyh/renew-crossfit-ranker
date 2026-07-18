package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eunho.workoutranker.domain.model.ExerciseType
import kotlinx.coroutines.delay
import com.eunho.workoutranker.domain.model.MeasurementMode
import com.eunho.workoutranker.presentation.workout.SessionPhase
import com.eunho.workoutranker.presentation.workout.WorkoutSessionEffect
import com.eunho.workoutranker.presentation.workout.WorkoutSessionIntent
import com.eunho.workoutranker.presentation.workout.WorkoutSessionState
import com.eunho.workoutranker.presentation.workout.WorkoutSessionViewModel
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.btn_finish_workout
import com.eunho.workoutranker.resources.workout_guide_deeper
import com.eunho.workoutranker.resources.workout_guide_no_pose
import com.eunho.workoutranker.resources.workout_positioning
import com.eunho.workoutranker.ui.component.downGuideRes
import com.eunho.workoutranker.ui.component.formatDuration
import com.eunho.workoutranker.ui.component.labelRes
import com.eunho.workoutranker.ui.component.upGuideRes
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 카메라 측정 화면 (공용) — 세션 상태(단계/횟수/시간/저장)는 뷰모델이 소유,
 * 플랫폼별 카메라 뷰는 프레임 감지 결과만 올림
 * */
@Composable
fun WorkoutCameraScreen(
    exerciseType: ExerciseType,
    onFinish: (saved: Boolean) -> Unit,
    viewModel: WorkoutSessionViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showCelebration by remember { mutableStateOf(false) }

    LaunchedEffect(exerciseType) {
        viewModel.onIntent(WorkoutSessionIntent.Start(exerciseType))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is WorkoutSessionEffect.SessionFinished -> onFinish(effect.saved)
                WorkoutSessionEffect.GoalAchieved -> showCelebration = true
            }
        }
    }

    // 연출 자동 해제
    LaunchedEffect(showCelebration) {
        if (showCelebration) {
            delay(2_500L)
            showCelebration = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(state.exerciseType.labelRes()),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatDuration(state.elapsedSeconds),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            WorkoutCameraView(
                exerciseType = state.exerciseType,
                onPoseFrame = { viewModel.onIntent(WorkoutSessionIntent.PoseFrameProcessed(it)) },
                modifier = Modifier.fillMaxSize()
            )

            // 감지된 관절 스켈레톤
            PoseSkeletonOverlay(
                frame = state.skeleton,
                imageAspectRatio = state.skeletonAspect,
                isMirrored = state.skeletonMirrored,
                modifier = Modifier.fillMaxSize()
            )

            // 대형 측정값 오버레이 — REPS: 횟수(증가 애니메이션) / HOLD: 유지시간
            MeasurementBadge(
                state = state,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )

            // 수축 진행도 게이지 (우측) — 포지셔닝 중엔 흐리게
            PoseGauge(
                progress = if (state.phase == SessionPhase.ACTIVE) state.poseProgress else null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(0.6f)
                    .padding(end = 12.dp)
            )

            // 목표 달성 연출
            if (showCelebration) {
                GoalCelebration(modifier = Modifier.fillMaxSize())
            }

            // 가이드 문구 (하단) — 포지셔닝 > 깊이 힌트 > 단계별 가이드
            Text(
                text = guideText(state),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    // 카메라 뷰 하단의 전환 버튼과 겹치지 않게 띄움
                    .padding(bottom = 88.dp)
                    .background(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Button(
            onClick = { viewModel.onIntent(WorkoutSessionIntent.Finish) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.btn_finish_workout))
        }
    }
}

@Composable
private fun guideText(state: WorkoutSessionState): String = when {
    state.phase == SessionPhase.POSITIONING -> stringResource(Res.string.workout_positioning)
    state.showDepthHint -> stringResource(Res.string.workout_guide_deeper)
    state.poseProgress == null -> stringResource(Res.string.workout_guide_no_pose)
    state.isDownPhase -> stringResource(state.exerciseType.upGuideRes())
    else -> stringResource(state.exerciseType.downGuideRes())
}

/**
 * 대형 측정값 배지 — rep 증가 순간 스케일 애니메이션으로 강조
 * */
@Composable
private fun MeasurementBadge(
    state: WorkoutSessionState,
    modifier: Modifier = Modifier
) {
    val valueColor = if (state.goalAchieved) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }
    // 목표가 있으면 "측정값/목표" 형식
    val goalSuffix = state.goalTarget?.let { target ->
        when (state.exerciseType.mode) {
            MeasurementMode.REPS -> "/$target"
            MeasurementMode.HOLD -> "/${formatDuration(target.toLong())}"
        }
    } ?: ""

    Box(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 28.dp, vertical = 4.dp)
    ) {
        when (state.exerciseType.mode) {
            MeasurementMode.REPS -> AnimatedContent(
                targetState = state.repCount,
                transitionSpec = {
                    (scaleIn(initialScale = 1.6f) + fadeIn()) togetherWith fadeOut()
                }
            ) { count ->
                Text(
                    text = "$count$goalSuffix",
                    style = MaterialTheme.typography.displayMedium,
                    color = valueColor
                )
            }
            MeasurementMode.HOLD -> Text(
                text = "${formatDuration(state.holdSeconds)}$goalSuffix",
                style = MaterialTheme.typography.displayMedium,
                color = valueColor
            )
        }
    }
}

/**
 * 수축 진행도 세로 게이지 — 아래에서 위로 채워지고, 목표(1.0) 도달 시 색 강조
 * */
@Composable
private fun PoseGauge(
    progress: Float?,
    modifier: Modifier = Modifier
) {
    val trackColor = Color.Black.copy(alpha = 0.35f)
    val fillColor = when {
        progress == null -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        progress >= 1f -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .width(14.dp)
            .background(color = trackColor, shape = RoundedCornerShape(7.dp))
    ) {
        // 목표선 (최상단)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(1.dp))
                .padding(vertical = 1.dp)
        )
        // 채움 (아래 -> 위)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(progress ?: 0f)
                .background(color = fillColor, shape = RoundedCornerShape(7.dp))
        )
    }
}
