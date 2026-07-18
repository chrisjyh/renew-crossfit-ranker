package com.eunho.workoutranker.presentation.dashboard

import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseSummariesUseCase
import com.eunho.workoutranker.domain.usecase.GetRecentSessionsUseCase
import com.eunho.workoutranker.testutil.FakeWorkoutRepository
import com.eunho.workoutranker.testutil.workoutSession
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repository: FakeWorkoutRepository) = DashboardViewModel(
        getExerciseSummaries = GetExerciseSummariesUseCase(repository),
        getRecentSessions = GetRecentSessionsUseCase(repository),
        getExerciseGoals = GetExerciseGoalsUseCase(repository),
    )

    @Test
    fun summaries_are_padded_to_all_exercise_types() = runTest(dispatcher) {
        // 스쿼트만 운동한 상태
        val vm = viewModel(FakeWorkoutRepository(listOf(workoutSession(1, ExerciseType.SQUAT, reps = 15))))
        advanceUntilIdle()

        val summaries = vm.state.value.summaries
        assertEquals(ExerciseType.entries.toList(), summaries.map { it.type })
        assertEquals(15, summaries.first { it.type == ExerciseType.SQUAT }.totalReps.toInt())
        assertEquals(0, summaries.first { it.type == ExerciseType.PUSH_UP }.totalReps.toInt())
        assertEquals(null, summaries.first { it.type == ExerciseType.PULL_UP }.lastWorkoutDate)
    }

    @Test
    fun recent_sessions_flow_into_state() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository(listOf(workoutSession(1), workoutSession(2)))
        val vm = viewModel(repository)
        advanceUntilIdle()

        assertEquals(listOf(1L, 2L), vm.state.value.recentSessions.map { it.id })

        // DB 변경(flow 갱신) 반영
        repository.sessionsFlow.value = listOf(workoutSession(3))
        advanceUntilIdle()
        assertEquals(listOf(3L), vm.state.value.recentSessions.map { it.id })
    }
}
