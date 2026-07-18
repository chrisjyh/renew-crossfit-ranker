package com.eunho.workoutranker.presentation.workout

import androidx.lifecycle.viewModelScope
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.usecase.AddWorkoutSessionUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.pose.BodyPoint
import com.eunho.workoutranker.pose.PoseFrame
import com.eunho.workoutranker.pose.PoseFrameFeedback
import com.eunho.workoutranker.pose.PosePoint
import com.eunho.workoutranker.pose.RepFrameResult
import com.eunho.workoutranker.testutil.FakeWorkoutRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutSessionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: FakeWorkoutRepository = FakeWorkoutRepository()) =
        WorkoutSessionViewModel(
            AddWorkoutSessionUseCase(repository),
            GetExerciseGoalsUseCase(repository),
        )

    // runTest는 종료 시 스케줄러가 idle이 될 때까지 대기하므로,
    // 타이머 루프가 살아있으면 테스트 본문 마지막에 반드시 스코프를 취소해야 함
    private fun WorkoutSessionViewModel.cleanup() = viewModelScope.cancel()

    private val testFrame = PoseFrame(mapOf(BodyPoint.NOSE to PosePoint(0.5f, 0.3f)))

    private fun feedback(
        repCompleted: Boolean = false,
        progress: Float? = 0.5f,
        isDown: Boolean = false,
    ) = PoseFrameFeedback(
        result = RepFrameResult(repCompleted = repCompleted, progress = progress, isDown = isDown),
        frame = testFrame,
        imageAspectRatio = 0.75f,
        isMirrored = true,
    )

    private fun repFeedback() = feedback(repCompleted = true, progress = 1f)

    private fun missFeedback() = PoseFrameFeedback(
        result = RepFrameResult(repCompleted = false, progress = null, isDown = false),
        frame = PoseFrame(emptyMap()),
        imageAspectRatio = 0.75f,
        isMirrored = true,
    )

    /**
     * 포지셔닝 통과 — 연속 인식 프레임 25회 공급해 ACTIVE 전환
     * */
    private fun WorkoutSessionViewModel.activate() {
        repeat(25) { onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.1f))) }
    }

    // --- 포지셔닝 가이드 ---

    @Test
    fun session_starts_in_positioning_phase_without_timer() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))

        advanceTimeBy(3_500L)

        assertEquals(SessionPhase.POSITIONING, vm.state.value.phase)
        assertEquals(0, vm.state.value.elapsedSeconds)
        vm.cleanup()
    }

    @Test
    fun sustained_recognition_activates_session_and_starts_timer() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))

        repeat(24) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback())) }
        assertEquals(SessionPhase.POSITIONING, vm.state.value.phase)

        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback()))
        assertEquals(SessionPhase.ACTIVE, vm.state.value.phase)

        advanceTimeBy(2_500L)
        assertEquals(2, vm.state.value.elapsedSeconds)
        vm.cleanup()
    }

    @Test
    fun recognition_gap_resets_positioning_streak() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))

        repeat(24) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback())) }
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(missFeedback()))
        repeat(24) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback())) }

        assertEquals(SessionPhase.POSITIONING, vm.state.value.phase)
        vm.cleanup()
    }

    @Test
    fun reps_are_ignored_while_positioning() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))

        repeat(5) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }

        assertEquals(0, vm.state.value.repCount)
        vm.cleanup()
    }

    // --- 기본 REPS 동작 ---

    @Test
    fun rep_detected_increments_count() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.PUSH_UP))
        vm.activate()

        repeat(3) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }

        assertEquals(3, vm.state.value.repCount)
        assertEquals(ExerciseType.PUSH_UP, vm.state.value.exerciseType)
        vm.cleanup()
    }

    @Test
    fun finish_saves_session_and_emits_saved() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val vm = createViewModel(repository)
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()
        advanceTimeBy(5_500L)
        repeat(10) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }

        vm.onIntent(WorkoutSessionIntent.Finish)
        val effect = vm.effect.first()

        assertEquals(WorkoutSessionEffect.SessionFinished(saved = true), effect)
        assertEquals(1, repository.addedSessions.size)
        val saved = repository.addedSessions.first()
        assertEquals(ExerciseType.SQUAT, saved.exerciseType)
        assertEquals(10, saved.reps)
        assertEquals(5, saved.durationSeconds)
        vm.cleanup()
    }

    @Test
    fun finish_with_zero_reps_skips_save_but_still_emits() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val vm = createViewModel(repository)
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))

        vm.onIntent(WorkoutSessionIntent.Finish)
        val effect = vm.effect.first()

        assertEquals(WorkoutSessionEffect.SessionFinished(saved = false), effect)
        assertTrue(repository.addedSessions.isEmpty())
        vm.cleanup()
    }

    @Test
    fun start_resets_previous_session_state() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()
        repeat(5) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }
        advanceTimeBy(10_500L)

        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.PULL_UP))

        assertEquals(SessionPhase.POSITIONING, vm.state.value.phase)
        assertEquals(0, vm.state.value.repCount)
        assertEquals(0, vm.state.value.elapsedSeconds)
        assertEquals(ExerciseType.PULL_UP, vm.state.value.exerciseType)
        vm.cleanup()
    }

    @Test
    fun pose_frame_updates_progress_phase_and_skeleton() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()

        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.5f, isDown = true)))

        assertEquals(0.5f, vm.state.value.poseProgress)
        assertEquals(true, vm.state.value.isDownPhase)
        assertEquals(testFrame, vm.state.value.skeleton)
        assertEquals(0.75f, vm.state.value.skeletonAspect)
        assertEquals(true, vm.state.value.skeletonMirrored)
        vm.cleanup()
    }

    // --- HOLD 모드 (플랭크) ---

    @Test
    fun hold_mode_accumulates_seconds_only_while_holding() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.PLANK))
        vm.activate()

        // 유지 중 3초
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 1f, isDown = true)))
        advanceTimeBy(3_500L)
        // 자세 무너짐 2초
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.3f, isDown = false)))
        advanceTimeBy(2_000L)

        assertEquals(3, vm.state.value.holdSeconds)
        assertTrue(vm.state.value.elapsedSeconds >= 5)
        vm.cleanup()
    }

    @Test
    fun hold_mode_saves_hold_seconds_as_reps() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val vm = createViewModel(repository)
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.PLANK))
        vm.activate()

        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 1f, isDown = true)))
        advanceTimeBy(4_500L)

        vm.onIntent(WorkoutSessionIntent.Finish)
        vm.effect.first()

        assertEquals(1, repository.addedSessions.size)
        assertEquals(4, repository.addedSessions.first().reps)
        vm.cleanup()
    }

    // --- 부분 rep 힌트 ---

    @Test
    fun partial_descent_shows_depth_hint() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()

        // 절반(0.7)까지 내려갔다가 rep 없이 복귀
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.7f)))
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.1f)))

        assertTrue(vm.state.value.showDepthHint)
        vm.cleanup()
    }

    @Test
    fun depth_hint_clears_after_duration() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()

        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.7f)))
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.1f)))
        assertTrue(vm.state.value.showDepthHint)

        repeat(50) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.1f))) }
        assertFalse(vm.state.value.showDepthHint)
        vm.cleanup()
    }

    @Test
    fun completed_rep_does_not_trigger_depth_hint() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()

        // 완전한 rep: 1.0 도달 후 rep 완성 프레임 → 복귀
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 1f, isDown = true)))
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(repCompleted = true, progress = 0.3f)))
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.1f)))

        assertFalse(vm.state.value.showDepthHint)
        assertEquals(1, vm.state.value.repCount)
        vm.cleanup()
    }

    // --- 목표 달성 ---

    @Test
    fun start_loads_goal_target_for_exercise() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.goalsFlow.value = mapOf(ExerciseType.SQUAT to 20)
        val vm = createViewModel(repository)

        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        advanceTimeBy(100L)

        assertEquals(20, vm.state.value.goalTarget)
        vm.cleanup()
    }

    @Test
    fun reaching_rep_goal_emits_goal_achieved_once() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.goalsFlow.value = mapOf(ExerciseType.SQUAT to 3)
        val vm = createViewModel(repository)
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        advanceTimeBy(100L)
        vm.activate()

        // 목표(3회) 초과까지 5회 수행 — 달성 effect는 1회만
        repeat(5) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }

        assertEquals(WorkoutSessionEffect.GoalAchieved, vm.effect.first())
        assertTrue(vm.state.value.goalAchieved)
        assertEquals(5, vm.state.value.repCount)
        vm.cleanup()
    }

    @Test
    fun hold_goal_achieved_via_timer_ticks() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.goalsFlow.value = mapOf(ExerciseType.PLANK to 3)
        val vm = createViewModel(repository)
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.PLANK))
        advanceTimeBy(100L)
        vm.activate()

        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 1f, isDown = true)))
        advanceTimeBy(3_500L)

        assertEquals(WorkoutSessionEffect.GoalAchieved, vm.effect.first())
        assertTrue(vm.state.value.goalAchieved)
        vm.cleanup()
    }

    @Test
    fun no_goal_means_no_achievement_effect() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        advanceTimeBy(100L)
        vm.activate()

        repeat(10) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(repFeedback())) }

        assertNull(vm.state.value.goalTarget)
        assertFalse(vm.state.value.goalAchieved)
        vm.cleanup()
    }

    // --- 미인식 관용(hold) — 문구/게이지/스켈레톤 깜빡임 방지 ---

    @Test
    fun brief_pose_loss_keeps_previous_display_state() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.7f, isDown = true)))

        // tolerance(12프레임) 미만의 순간 유실 — 이전 상태 유지
        repeat(11) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(missFeedback())) }

        assertEquals(0.7f, vm.state.value.poseProgress)
        assertEquals(true, vm.state.value.isDownPhase)
        assertNotNull(vm.state.value.skeleton)
        vm.cleanup()
    }

    @Test
    fun sustained_pose_loss_clears_display_state() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.7f)))

        repeat(12) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(missFeedback())) }

        assertNull(vm.state.value.poseProgress)
        assertNull(vm.state.value.skeleton)
        vm.cleanup()
    }

    @Test
    fun reacquired_pose_resets_loss_streak() = runTest(dispatcher) {
        val vm = createViewModel()
        vm.onIntent(WorkoutSessionIntent.Start(ExerciseType.SQUAT))
        vm.activate()
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.7f)))

        // 유실 11회 후 재인식 — streak 리셋, 이후 다시 11회 유실해도 유지
        repeat(11) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(missFeedback())) }
        vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(feedback(progress = 0.3f)))
        repeat(11) { vm.onIntent(WorkoutSessionIntent.PoseFrameProcessed(missFeedback())) }

        assertEquals(0.3f, vm.state.value.poseProgress)
        vm.cleanup()
    }
}
