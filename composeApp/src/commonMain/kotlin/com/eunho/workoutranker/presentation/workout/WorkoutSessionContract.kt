package com.eunho.workoutranker.presentation.workout

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.pose.PoseFrame
import com.eunho.workoutranker.pose.PoseFrameFeedback
import com.eunho.workoutranker.presentation.mvi.SideEffect
import com.eunho.workoutranker.presentation.mvi.UiIntent
import com.eunho.workoutranker.presentation.mvi.UiState

/**
 * 세션 단계 — POSITIONING: 필요 관절이 안정적으로 보일 때까지 대기 / ACTIVE: 측정 중
 * */
enum class SessionPhase {
    POSITIONING,
    ACTIVE,
}

data class WorkoutSessionState(
    val exerciseType: ExerciseType = ExerciseType.SQUAT,
    val phase: SessionPhase = SessionPhase.POSITIONING,
    val repCount: Int = 0,
    val elapsedSeconds: Long = 0,
    /** HOLD 모드 누적 유지 초 (플랭크) */
    val holdSeconds: Long = 0,
    /** 이 종목의 목표값 (REPS: 횟수 / HOLD: 초), null = 목표 없음 */
    val goalTarget: Int? = null,
    /** 이번 세션에서 목표 달성 여부 */
    val goalAchieved: Boolean = false,
    val isSaving: Boolean = false,
    /** 0..1 수축 진행도 (게이지), null = 자세 미인식 (일시 유실은 hold로 유지됨) */
    val poseProgress: Float? = null,
    /** 수축(DOWN) 단계 여부 — 가이드 문구 분기용 */
    val isDownPhase: Boolean = false,
    /** 부분 rep 힌트 ("조금만 더 깊이!") 표시 여부 */
    val showDepthHint: Boolean = false,
    /** 스켈레톤 오버레이용 관절 좌표 (미인식 hold 적용됨) */
    val skeleton: PoseFrame? = null,
    /** 분석 이미지 가로/세로 비 — 오버레이 좌표 매핑용 */
    val skeletonAspect: Float = 3f / 4f,
    /** 전면 카메라 미러링 여부 */
    val skeletonMirrored: Boolean = false,
) : UiState

sealed interface WorkoutSessionIntent : UiIntent {
    data class Start(val type: ExerciseType) : WorkoutSessionIntent
    data class PoseFrameProcessed(val feedback: PoseFrameFeedback) : WorkoutSessionIntent
    data object Finish : WorkoutSessionIntent
}

sealed interface WorkoutSessionEffect : SideEffect {
    /**
     * 세션 종료 — saved=false면 0회라 저장을 건너뜀
     * */
    data class SessionFinished(val saved: Boolean) : WorkoutSessionEffect

    /**
     * 목표 최초 달성 순간 (success 연출 트리거)
     * */
    data object GoalAchieved : WorkoutSessionEffect
}
