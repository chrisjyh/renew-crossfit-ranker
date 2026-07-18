package com.eunho.workoutranker.pose

import kotlinx.datetime.Clock

/**
 * 프레임 처리 결과 — UI 실시간 피드백용
 * */
data class RepFrameResult(
    /** 이 프레임에 rep 1회 완성 */
    val repCompleted: Boolean,
    /** 0..1 수축 진행도 (1.0 = 카운트 조건 도달), null = 관절 미감지 */
    val progress: Float?,
    /** 상태머신이 DOWN(수축) 단계인지 */
    val isDown: Boolean,
)

/**
 * 카메라 뷰 -> UI로 전달되는 프레임 단위 피드백 (감지 결과 + 스켈레톤 표시 정보)
 * */
data class PoseFrameFeedback(
    val result: RepFrameResult,
    /** 정규화 관절 좌표 — 스켈레톤 오버레이용 */
    val frame: PoseFrame,
    /** 분석 이미지(회전 보정 후) width/height — 오버레이 좌표 매핑용 */
    val imageAspectRatio: Float,
    /** 전면 카메라 미러링 여부 — 오버레이 x 반전용 */
    val isMirrored: Boolean,
)

/**
 * 운동 1회(rep) 감지기
 * */
interface RepDetector {
    fun onFrame(frame: PoseFrame): RepFrameResult

    fun reset()
}

internal val systemMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() }

/**
 * UP -> (isDownPose) -> DOWN 유지(minHoldMillis 이상) -> (isUpPose) -> rep 완성 상태머신
 * - 랜드마크 누락(null) 시 상태 유지
 * - rep 완성 후 cooldownMillis 동안 새 down 진입 무시 (중복 카운트 방지)
 * */
abstract class CyclicRepDetector(
    private val minHoldMillis: Long = 300L,
    private val cooldownMillis: Long = 500L,
    private val clock: () -> Long = systemMillis,
) : RepDetector {

    private enum class Phase { UP, DOWN }

    private var phase = Phase.UP
    private var downStartedAt = 0L
    private var lastRepAt = Long.MIN_VALUE / 2

    /**
     * 프레임당 1회, predicate들보다 먼저 호출 — EMA/기준선 등 내부 상태 갱신용
     * */
    protected open fun onFrameStart(frame: PoseFrame) {}

    /**
     * 수축 자세(스쿼트 하강, 푸시업 하강, 풀업 상단 등) 여부 — null이면 관절 미감지
     * */
    protected abstract fun isDownPose(frame: PoseFrame): Boolean?

    /**
     * 복귀 자세 여부 — null이면 관절 미감지
     * */
    protected abstract fun isUpPose(frame: PoseFrame): Boolean?

    /**
     * 수축 진행도 0..1 (게이지 표시용) — null이면 관절 미감지
     * */
    protected abstract fun downProgress(frame: PoseFrame): Float?

    /**
     * 상태머신이 UP(복귀) 단계인지 — 하위 detector의 기준선 갱신 조건용
     * */
    protected val isUpPhase: Boolean
        get() = phase == Phase.UP

    override fun onFrame(frame: PoseFrame): RepFrameResult {
        onFrameStart(frame)
        val now = clock()
        var repCompleted = false
        when (phase) {
            Phase.UP -> {
                if (isDownPose(frame) == true && now - lastRepAt >= cooldownMillis) {
                    phase = Phase.DOWN
                    downStartedAt = now
                }
            }
            Phase.DOWN -> {
                if (isUpPose(frame) == true) {
                    phase = Phase.UP
                    if (now - downStartedAt >= minHoldMillis) {
                        lastRepAt = now
                        repCompleted = true
                    }
                }
            }
        }
        return RepFrameResult(
            repCompleted = repCompleted,
            progress = downProgress(frame),
            isDown = phase == Phase.DOWN,
        )
    }

    override fun reset() {
        phase = Phase.UP
        downStartedAt = 0L
        lastRepAt = Long.MIN_VALUE / 2
        onReset()
    }

    /**
     * 하위 detector의 내부 캐시(EMA 등) 초기화 훅
     * */
    protected open fun onReset() {}
}
