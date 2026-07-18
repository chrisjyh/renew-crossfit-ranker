package com.eunho.workoutranker.pose

import com.eunho.workoutranker.domain.model.ExerciseType

/**
 * 종목별 감지기 팩토리 — 종목 추가 시 여기와 ExerciseType만 수정
 * */
fun repDetectorFor(
    type: ExerciseType,
    clock: () -> Long = systemMillis,
): RepDetector = when (type) {
    ExerciseType.SQUAT -> SquatDetector(clock = clock)
    ExerciseType.PUSH_UP -> PushUpDetector(clock = clock)
    ExerciseType.PULL_UP -> PullUpDetector(clock = clock)
    ExerciseType.LUNGE -> LungeDetector(clock = clock)
    ExerciseType.PLANK -> PlankDetector()
}

/**
 * 각도 -> 수축 진행도 선형 매핑 (upAngle=0, downAngle=1)
 * */
internal fun progressOf(angle: Double, upAngle: Double, downAngle: Double): Float =
    ((upAngle - angle) / (upAngle - downAngle)).toFloat().coerceIn(0f, 1f)

/**
 * 지수이동평균 스무더 — 관절각 지터 억제용. raw가 null(미감지)이면 캐시 무효화
 * */
internal class EmaSmoother(private val alpha: Double) {
    var value: Double? = null
        private set

    fun update(raw: Double?): Double? {
        val prev = value
        value = when {
            raw == null -> null
            prev == null -> raw
            else -> prev + alpha * (raw - prev)
        }
        return value
    }

    fun reset() {
        value = null
    }
}

private val KNEE_LEFT = Triple(BodyPoint.LEFT_HIP, BodyPoint.LEFT_KNEE, BodyPoint.LEFT_ANKLE)
private val KNEE_RIGHT = Triple(BodyPoint.RIGHT_HIP, BodyPoint.RIGHT_KNEE, BodyPoint.RIGHT_ANKLE)
private val ELBOW_LEFT = Triple(BodyPoint.LEFT_SHOULDER, BodyPoint.LEFT_ELBOW, BodyPoint.LEFT_WRIST)
private val ELBOW_RIGHT = Triple(BodyPoint.RIGHT_SHOULDER, BodyPoint.RIGHT_ELBOW, BodyPoint.RIGHT_WRIST)

/**
 * 관절각 히스테리시스 사이클 감지기 — 각도가 downAngle 아래로 수축했다가
 * upAngle 위로 복귀하면 1 rep (푸시업/풀업 계열)
 * */
abstract class AngleCycleDetector(
    private val downAngle: Double,
    private val upAngle: Double,
    clock: () -> Long,
) : CyclicRepDetector(clock = clock) {

    /** 기준 관절각 — null이면 관절 미감지 */
    protected abstract fun angleOf(frame: PoseFrame): Double?

    override fun isDownPose(frame: PoseFrame): Boolean? =
        angleOf(frame)?.let { it < downAngle }

    override fun isUpPose(frame: PoseFrame): Boolean? =
        angleOf(frame)?.let { it > upAngle }

    override fun downProgress(frame: PoseFrame): Float? =
        angleOf(frame)?.let { progressOf(it, upAngle, downAngle) }
}

/**
 * 하체 사이클 감지기 (스쿼트/런지 공통) —
 * 무릎각 EMA 스무딩 + 서 있는 hip 기준선(느린 EMA) 대비 하강량으로 깊이 판정
 * */
abstract class HipDropCycleDetector(
    private val downKneeAngle: Double,
    private val upKneeAngle: Double,
    private val minHipDrop: Float,
    clock: () -> Long,
) : CyclicRepDetector(clock = clock) {

    private val kneeAngle = EmaSmoother(ANGLE_EMA_ALPHA)
    private var standingHipY: Float? = null
    private var currentHipY: Float? = null

    /** 무릎각 원시값 (양측 결합 방식은 종목별로 다름) — null이면 관절 미감지 */
    protected abstract fun rawKneeAngle(frame: PoseFrame): Double?

    override fun onFrameStart(frame: PoseFrame) {
        val angle = kneeAngle.update(rawKneeAngle(frame))
        currentHipY = frame.bilateralY(BodyPoint.LEFT_HIP, BodyPoint.RIGHT_HIP)

        // 서 있는(UP 단계 + 무릎 거의 폄) 동안 hip 기준 높이를 천천히 갱신
        val hipY = currentHipY
        if (isUpPhase && angle != null && angle > STANDING_KNEE_ANGLE && hipY != null) {
            val prev = standingHipY
            standingHipY = if (prev == null) hipY else prev + BASELINE_EMA_ALPHA * (hipY - prev)
        }
    }

    override fun isDownPose(frame: PoseFrame): Boolean? {
        val angle = kneeAngle.value ?: return null
        val deepEnough = when {
            standingHipY == null -> true // 기준선 미확보(진입 직후) — 무릎각만으로 판정
            else -> {
                val hipY = currentHipY ?: return null
                hipY - standingHipY!! > minHipDrop
            }
        }
        return angle < downKneeAngle && deepEnough
    }

    override fun isUpPose(frame: PoseFrame): Boolean? =
        kneeAngle.value?.let { it > upKneeAngle }

    override fun downProgress(frame: PoseFrame): Float? =
        kneeAngle.value?.let { progressOf(it, upKneeAngle, downKneeAngle) }

    override fun onReset() {
        kneeAngle.reset()
        standingHipY = null
        currentHipY = null
    }

    private companion object {
        const val STANDING_KNEE_ANGLE = 160.0
        /** 무릎각 지터 억제용 EMA 계수 (클수록 민감) */
        const val ANGLE_EMA_ALPHA = 0.4
        /** 서 있는 기준 높이 보정용 느린 EMA 계수 */
        const val BASELINE_EMA_ALPHA = 0.15f
    }
}

/**
 * 스쿼트 — 양측 무릎각 평균 기준
 * */
class SquatDetector(
    clock: () -> Long = systemMillis,
) : HipDropCycleDetector(
    downKneeAngle = 110.0,
    upKneeAngle = 150.0,
    minHipDrop = 0.08f,
    clock = clock,
) {
    override fun rawKneeAngle(frame: PoseFrame): Double? =
        frame.bilateralAngle(KNEE_LEFT, KNEE_RIGHT)
}

/**
 * 런지 — 더 굽은 다리(앞다리) 무릎각 기준
 * */
class LungeDetector(
    clock: () -> Long = systemMillis,
) : HipDropCycleDetector(
    downKneeAngle = 100.0,
    upKneeAngle = 150.0,
    minHipDrop = 0.10f,
    clock = clock,
) {
    override fun rawKneeAngle(frame: PoseFrame): Double? =
        frame.bilateralMinAngle(KNEE_LEFT, KNEE_RIGHT)
}

/**
 * 푸시업 — 양측 어깨-팔꿈치-손목 각도
 * */
class PushUpDetector(
    clock: () -> Long = systemMillis,
) : AngleCycleDetector(
    downAngle = 95.0,
    upAngle = 150.0,
    clock = clock,
) {
    override fun angleOf(frame: PoseFrame): Double? =
        frame.bilateralAngle(ELBOW_LEFT, ELBOW_RIGHT)
}

/**
 * 풀업 — 팔꿈치 각도 + 코가 손목(봉 높이 근사)보다 위
 * "down" = 당겨 올라간 상단, "up" = 데드행
 * */
class PullUpDetector(
    clock: () -> Long = systemMillis,
) : AngleCycleDetector(
    downAngle = 80.0,
    upAngle = 150.0,
    clock = clock,
) {
    override fun angleOf(frame: PoseFrame): Double? =
        frame.bilateralAngle(ELBOW_LEFT, ELBOW_RIGHT)

    override fun isDownPose(frame: PoseFrame): Boolean? {
        val bentEnough = super.isDownPose(frame) ?: return null
        val noseY = frame.points[BodyPoint.NOSE]?.y ?: return null
        val wristY = frame.bilateralY(BodyPoint.LEFT_WRIST, BodyPoint.RIGHT_WRIST) ?: return null
        // 팔이 접히고 코가 손목보다 위
        return bentEnough && noseY < wristY
    }
}

/**
 * 플랭크 — 몸 일직선 유지 감지 (사이클 없음, 유지 초는 세션 VM 타이머가 누적)
 * progress = 일직선 품질, isDown = 유지 중
 * */
class PlankDetector : RepDetector {

    private val bodyAngle = EmaSmoother(ANGLE_EMA_ALPHA)

    override fun onFrame(frame: PoseFrame): RepFrameResult {
        val torsoAngle = frame.bilateralAngle(TORSO_LEFT, TORSO_RIGHT)
        val legAngle = frame.bilateralAngle(KNEE_LEFT, KNEE_RIGHT)
        val rawAngle = when {
            torsoAngle != null && legAngle != null -> minOf(torsoAngle, legAngle)
            else -> torsoAngle ?: legAngle
        }
        val angle = bodyAngle.update(rawAngle)

        return RepFrameResult(
            repCompleted = false,
            progress = angle?.let { progressOf(it, SAG_BODY_ANGLE, STRAIGHT_BODY_ANGLE) },
            isDown = angle != null && angle > HOLD_BODY_ANGLE,
        )
    }

    override fun reset() {
        bodyAngle.reset()
    }

    private companion object {
        val TORSO_LEFT = Triple(BodyPoint.LEFT_SHOULDER, BodyPoint.LEFT_HIP, BodyPoint.LEFT_KNEE)
        val TORSO_RIGHT = Triple(BodyPoint.RIGHT_SHOULDER, BodyPoint.RIGHT_HIP, BodyPoint.RIGHT_KNEE)

        /** 이 각도 이상이면 유지 중으로 판정 */
        const val HOLD_BODY_ANGLE = 150.0
        /** progress 매핑 구간: 처짐(0) -> 일직선(1) */
        const val SAG_BODY_ANGLE = 120.0
        const val STRAIGHT_BODY_ANGLE = 170.0
        const val ANGLE_EMA_ALPHA = 0.4
    }
}
