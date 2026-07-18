package com.eunho.workoutranker.presentation.workout

import androidx.lifecycle.viewModelScope
import com.eunho.workoutranker.domain.model.MeasurementMode
import com.eunho.workoutranker.domain.model.NewWorkoutSession
import com.eunho.workoutranker.domain.usecase.AddWorkoutSessionUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.presentation.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 카메라 측정 세션 뷰모델 — 단계(포지셔닝/측정)/횟수/유지시간/목표/저장 소유
 * 플랫폼 카메라 뷰는 프레임 감지 결과만 올림
 * */
class WorkoutSessionViewModel(
    private val addWorkoutSession: AddWorkoutSessionUseCase,
    private val getExerciseGoals: GetExerciseGoalsUseCase,
) : BaseViewModel<WorkoutSessionState, WorkoutSessionIntent, WorkoutSessionEffect>(
    WorkoutSessionState()
) {

    private var timerJob: Job? = null

    // 연속 미인식 프레임 수 — POSE_LOSS_TOLERANCE 미만이면 이전 표시 상태 유지 (깜빡임 방지)
    private var missStreak = 0

    // 포지셔닝 단계: 연속 인식 프레임 수 — READY_FRAMES 도달 시 측정 시작
    private var readyStreak = 0

    // 부분 rep 감지: 마지막 복귀 이후 최고 진행도 / 힌트 표시 잔여 프레임
    private var peakProgress = 0f
    private var hintFramesLeft = 0

    override fun onIntent(intent: WorkoutSessionIntent) {
        when (intent) {
            is WorkoutSessionIntent.Start -> start(intent)
            is WorkoutSessionIntent.PoseFrameProcessed -> onPoseFrame(intent)
            WorkoutSessionIntent.Finish -> finish()
        }
    }

    private fun onPoseFrame(intent: WorkoutSessionIntent.PoseFrameProcessed) {
        when (currentState.phase) {
            SessionPhase.POSITIONING -> onPositioningFrame(intent)
            SessionPhase.ACTIVE -> onActiveFrame(intent)
        }
    }

    /**
     * 포지셔닝 — 필요 관절이 READY_FRAMES 연속 감지되면 측정 시작 (카운트/타이머 정지 상태)
     * */
    private fun onPositioningFrame(intent: WorkoutSessionIntent.PoseFrameProcessed) {
        val feedback = intent.feedback
        reduce {
            copy(
                skeleton = feedback.frame.takeIf { it.points.isNotEmpty() },
                skeletonAspect = feedback.imageAspectRatio,
                skeletonMirrored = feedback.isMirrored,
                poseProgress = feedback.result.progress,
            )
        }
        if (feedback.result.progress != null) {
            readyStreak++
            if (readyStreak >= READY_FRAMES) {
                reduce { copy(phase = SessionPhase.ACTIVE) }
                startTimer()
            }
        } else {
            readyStreak = 0
        }
    }

    private fun onActiveFrame(intent: WorkoutSessionIntent.PoseFrameProcessed) {
        val result = intent.feedback.result

        if (hintFramesLeft > 0 && --hintFramesLeft == 0) {
            reduce { copy(showDepthHint = false) }
        }

        if (result.progress != null) {
            missStreak = 0
            trackPartialRep(result.progress, result.repCompleted)
            reduce {
                copy(
                    repCount = if (result.repCompleted) repCount + 1 else repCount,
                    poseProgress = result.progress,
                    isDownPhase = result.isDown,
                    skeleton = intent.feedback.frame,
                    skeletonAspect = intent.feedback.imageAspectRatio,
                    skeletonMirrored = intent.feedback.isMirrored,
                )
            }
            if (result.repCompleted) checkGoalAchieved()
        } else {
            missStreak++
            if (missStreak >= POSE_LOSS_TOLERANCE_FRAMES) {
                reduce { copy(poseProgress = null, isDownPhase = false, skeleton = null) }
            }
            // tolerance 미만이면 이전 progress/skeleton 유지 — 순간 유실로 문구가 깜빡이지 않게
        }
    }

    /**
     * 부분 rep 감지 — 절반 이상 내려갔다가 rep 없이 복귀하면 깊이 힌트 표시 (REPS 모드 전용)
     * */
    private fun trackPartialRep(progress: Float, repCompleted: Boolean) {
        if (currentState.exerciseType.mode != MeasurementMode.REPS) return
        if (repCompleted) {
            peakProgress = 0f
            return
        }
        if (progress > peakProgress) peakProgress = progress
        if (progress < PARTIAL_RESET_PROGRESS && peakProgress >= PARTIAL_MIN_PROGRESS) {
            if (peakProgress < 1f) {
                hintFramesLeft = HINT_DURATION_FRAMES
                reduce { copy(showDepthHint = true) }
            }
            peakProgress = 0f
        }
    }

    private fun start(intent: WorkoutSessionIntent.Start) {
        missStreak = 0
        readyStreak = 0
        peakProgress = 0f
        hintFramesLeft = 0
        timerJob?.cancel()
        reduce { WorkoutSessionState(exerciseType = intent.type) }
        viewModelScope.launch {
            val target = getExerciseGoals().first()[intent.type]
            // 조회 중 다른 종목으로 재시작된 경우 무시
            reduce { if (exerciseType == intent.type) copy(goalTarget = target) else this }
        }
    }

    /**
     * 측정값이 목표에 처음 도달하는 순간 1회만 달성 처리
     * */
    private fun checkGoalAchieved() {
        val state = currentState
        val target = state.goalTarget ?: return
        if (state.goalAchieved) return
        val measured = when (state.exerciseType.mode) {
            MeasurementMode.REPS -> state.repCount
            MeasurementMode.HOLD -> state.holdSeconds.toInt()
        }
        if (measured >= target) {
            reduce { copy(goalAchieved = true) }
            postEffect(WorkoutSessionEffect.GoalAchieved)
        }
    }

    /**
     * ACTIVE 전환 시 시작 — HOLD 모드는 틱마다 유지 여부를 보고 holdSeconds 누적
     * */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                reduce {
                    copy(
                        elapsedSeconds = elapsedSeconds + 1,
                        holdSeconds = if (exerciseType.mode == MeasurementMode.HOLD && isDownPhase) {
                            holdSeconds + 1
                        } else {
                            holdSeconds
                        },
                    )
                }
                if (currentState.exerciseType.mode == MeasurementMode.HOLD) {
                    checkGoalAchieved()
                }
            }
        }
    }

    private fun finish() {
        if (currentState.isSaving) return
        timerJob?.cancel()
        viewModelScope.launch {
            val state = currentState
            val measuredValue = when (state.exerciseType.mode) {
                MeasurementMode.REPS -> state.repCount
                MeasurementMode.HOLD -> state.holdSeconds.toInt()
            }
            // 0 세션은 저장하지 않음 (잘못 진입 후 바로 종료한 경우)
            val shouldSave = measuredValue > 0
            if (shouldSave) {
                reduce { copy(isSaving = true) }
                addWorkoutSession(
                    NewWorkoutSession(
                        exerciseType = state.exerciseType,
                        reps = measuredValue,
                        durationSeconds = state.elapsedSeconds,
                    )
                )
            }
            postEffect(WorkoutSessionEffect.SessionFinished(saved = shouldSave))
        }
    }

    private companion object {
        /** 이 프레임 수만큼 연속 미인식일 때만 표시 상태를 미인식으로 전환 (~0.5초 @ 25fps) */
        const val POSE_LOSS_TOLERANCE_FRAMES = 12

        /** 포지셔닝 -> 측정 전환에 필요한 연속 인식 프레임 수 (~1초 @ 25fps) */
        const val READY_FRAMES = 25

        /** 부분 rep 판정: 이 진행도 이상 내려갔다가 */
        const val PARTIAL_MIN_PROGRESS = 0.5f

        /** 이 진행도 밑으로 복귀하면 부분 rep으로 간주 */
        const val PARTIAL_RESET_PROGRESS = 0.2f

        /** 깊이 힌트 표시 시간 (~2초 @ 25fps) */
        const val HINT_DURATION_FRAMES = 50
    }
}
