package com.eunho.workoutranker.pose

import com.eunho.workoutranker.domain.model.ExerciseType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RepDetectorTest {

    private class TestClock(var now: Long = 1_000L) {
        val fn: () -> Long = { now }
    }

    /**
     * 카메라 스트림처럼 같은 프레임을 반복 공급 (EMA 수렴) — 완성된 rep 수 반환
     * */
    private fun feed(
        detector: RepDetector,
        clock: TestClock,
        frame: PoseFrame,
        times: Int,
        stepMillis: Long = 100L,
    ): Int {
        var completed = 0
        repeat(times) {
            if (detector.onFrame(frame).repCompleted) completed++
            clock.now += stepMillis
        }
        return completed
    }

    private fun squatCycle(
        detector: RepDetector,
        clock: TestClock,
        down: PoseFrame = squatDownFrame,
        up: PoseFrame = squatUpFrame,
    ): Int = feed(detector, clock, down, times = 8) + feed(detector, clock, up, times = 5)

    // --- 종목별 사이클 감지 ---

    @Test
    fun squat_counts_one_rep_per_down_up_cycle() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        assertEquals(0, feed(detector, clock, squatUpFrame, times = 5))
        assertEquals(1, squatCycle(detector, clock))
    }

    @Test
    fun squat_counts_with_right_side_only() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        // 왼쪽 관절이 전부 가려지고 오른쪽만 보여도 카운트
        assertEquals(
            1,
            squatCycle(detector, clock, down = squatDownFrameRightSide, up = squatUpFrameRightSide)
        )
    }

    @Test
    fun consecutive_squat_cycles_each_count() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        assertEquals(1, squatCycle(detector, clock))
        assertEquals(1, squatCycle(detector, clock))
        assertEquals(1, squatCycle(detector, clock))
    }

    @Test
    fun push_up_counts_one_rep_per_down_up_cycle() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.PUSH_UP, clock.fn)

        val completed = feed(detector, clock, pushUpDownFrame, times = 4) +
            feed(detector, clock, pushUpUpFrame, times = 2)
        assertEquals(1, completed)
    }

    @Test
    fun pull_up_counts_one_rep_per_top_hang_cycle() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.PULL_UP, clock.fn)

        val completed = feed(detector, clock, pullUpTopFrame, times = 4) +
            feed(detector, clock, pullUpHangFrame, times = 2)
        assertEquals(1, completed)
    }

    @Test
    fun lunge_counts_one_rep_per_down_up_cycle() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.LUNGE, clock.fn)

        // 앞다리만 깊게 굽는 자세 — 양측 최소각 기준으로 카운트
        val completed = feed(detector, clock, lungeUpFrame, times = 5)
            .let { it + feed(detector, clock, lungeDownFrame, times = 8) }
            .let { it + feed(detector, clock, lungeUpFrame, times = 5) }
        assertEquals(1, completed)
    }

    @Test
    fun plank_holding_when_body_straight() {
        val detector = repDetectorFor(ExerciseType.PLANK)

        val result = detector.onFrame(plankHoldFrame)
        assertTrue(result.isDown)
        assertEquals(1f, result.progress)
        assertFalse(result.repCompleted)
    }

    @Test
    fun plank_not_holding_when_hips_sag() {
        val detector = repDetectorFor(ExerciseType.PLANK)

        val result = detector.onFrame(plankSagFrame)
        assertFalse(result.isDown)
        assertNotNull(result.progress)
        assertTrue(result.progress!! < 0.5f, "expected low progress, got ${result.progress}")
    }

    @Test
    fun plank_progress_null_when_landmarks_missing() {
        val detector = repDetectorFor(ExerciseType.PLANK)

        val result = detector.onFrame(frame())
        assertNull(result.progress)
        assertFalse(result.isDown)
    }

    // --- 스쿼트 신규 로직 ---

    @Test
    fun single_spike_frame_is_absorbed_by_smoothing() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        feed(detector, clock, squatUpFrame, times = 5)
        // 인식 노이즈로 한 프레임만 딥 스쿼트 각도가 튀어도 EMA가 흡수 — 미카운트
        var completed = feed(detector, clock, squatDownFrame, times = 1)
        completed += feed(detector, clock, squatUpFrame, times = 5)
        assertEquals(0, completed)
    }

    @Test
    fun shallow_squat_is_not_counted() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        feed(detector, clock, squatUpFrame, times = 5)
        var completed = feed(detector, clock, squatShallowFrame, times = 8)
        completed += feed(detector, clock, squatUpFrame, times = 5)
        assertEquals(0, completed)
    }

    @Test
    fun knee_bend_without_hip_drop_is_not_counted() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        // 서 있는 프레임으로 hip 기준선 확보
        feed(detector, clock, squatUpFrame, times = 6)
        // 무릎각은 작지만 엉덩이가 내려가지 않은 자세 — 깊이 가드로 차단
        var completed = feed(detector, clock, squatNoDropFrame, times = 8)
        completed += feed(detector, clock, squatUpFrame, times = 5)
        assertEquals(0, completed)
    }

    @Test
    fun first_rep_works_without_standing_baseline() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        // 화면 진입 직후 바로 스쿼트 — 기준선 없이도 무릎각만으로 카운트
        assertEquals(1, squatCycle(detector, clock))
    }

    // --- 상태머신 공통 동작 ---

    @Test
    fun short_bounce_below_min_hold_is_ignored() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        // 10ms 간격 고속 프레임 — DOWN 유지 시간이 minHold(300ms) 미만
        var completed = feed(detector, clock, squatDownFrame, times = 8, stepMillis = 10L)
        completed += feed(detector, clock, squatUpFrame, times = 5, stepMillis = 10L)
        assertEquals(0, completed)
    }

    @Test
    fun missing_landmarks_keep_state_and_do_not_count() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)
        val emptyFrame = frame()

        feed(detector, clock, squatDownFrame, times = 8)
        // 관절 미감지 프레임 — 상태 유지, rep 없음
        assertEquals(0, feed(detector, clock, emptyFrame, times = 3))
        // 이후 복귀 시 정상 카운트
        assertEquals(1, feed(detector, clock, squatUpFrame, times = 5))
    }

    @Test
    fun reset_clears_progress() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        feed(detector, clock, squatDownFrame, times = 8)
        detector.reset()
        // reset 후 UP 상태 + 캐시 초기화 — 복귀 프레임만으로 rep이 완성되면 안 됨
        assertEquals(0, feed(detector, clock, squatUpFrame, times = 5))
    }

    // --- 진행도(게이지) 피드백 ---

    @Test
    fun progress_is_zero_when_standing_and_full_when_down() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        assertEquals(0f, detector.onFrame(squatUpFrame).progress)

        val fresh = repDetectorFor(ExerciseType.SQUAT, clock.fn)
        assertEquals(1f, fresh.onFrame(squatDownFrame).progress)
    }

    @Test
    fun progress_is_partial_at_mid_squat() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        // 얕은 스쿼트(무릎각 ~135도) — 중간 진행도
        val progress = detector.onFrame(squatShallowFrame).progress
        assertNotNull(progress)
        assertTrue(progress > 0.2f && progress < 0.7f, "expected mid progress, got $progress")
    }

    @Test
    fun progress_is_null_when_landmarks_missing() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        assertNull(detector.onFrame(frame()).progress)
    }

    @Test
    fun is_down_flag_follows_state_machine_phase() {
        val clock = TestClock()
        val detector = repDetectorFor(ExerciseType.SQUAT, clock.fn)

        assertFalse(detector.onFrame(squatUpFrame).isDown)
        // 기준선 없는 신규 detector — 첫 딥 프레임에서 DOWN 진입
        val fresh = repDetectorFor(ExerciseType.SQUAT, clock.fn)
        assertTrue(fresh.onFrame(squatDownFrame).isDown)
    }
}
