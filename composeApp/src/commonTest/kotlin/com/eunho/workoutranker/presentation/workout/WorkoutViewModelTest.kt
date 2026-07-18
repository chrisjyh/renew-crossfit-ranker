package com.eunho.workoutranker.presentation.workout

import com.eunho.workoutranker.domain.model.CameraCapability
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.domain.usecase.SetExerciseGoalUseCase
import com.eunho.workoutranker.testutil.FakeWorkoutRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {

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
        WorkoutViewModel(
            capability = CameraCapability(isCameraSupported = true),
            getExerciseGoals = GetExerciseGoalsUseCase(repository),
            setExerciseGoal = SetExerciseGoalUseCase(repository),
        )

    @Test
    fun goals_flow_into_state() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.goalsFlow.value = mapOf(ExerciseType.SQUAT to 20, ExerciseType.PLANK to 60)
        val vm = createViewModel(repository)
        advanceUntilIdle()

        assertEquals(20, vm.state.value.goals[ExerciseType.SQUAT])
        assertEquals(60, vm.state.value.goals[ExerciseType.PLANK])
    }

    @Test
    fun save_goal_persists_and_closes_dialog() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        val vm = createViewModel(repository)

        vm.onIntent(WorkoutIntent.OpenGoalDialog(ExerciseType.SQUAT))
        assertEquals(ExerciseType.SQUAT, vm.state.value.editingGoalFor)

        vm.onIntent(WorkoutIntent.SaveGoal(ExerciseType.SQUAT, 15))
        advanceUntilIdle()

        assertNull(vm.state.value.editingGoalFor)
        assertEquals(listOf(ExerciseType.SQUAT to 15), repository.setGoalCalls.toList())
        assertEquals(15, vm.state.value.goals[ExerciseType.SQUAT])
    }

    @Test
    fun delete_goal_passes_null_target() = runTest(dispatcher) {
        val repository = FakeWorkoutRepository()
        repository.goalsFlow.value = mapOf(ExerciseType.SQUAT to 20)
        val vm = createViewModel(repository)
        advanceUntilIdle()

        vm.onIntent(WorkoutIntent.SaveGoal(ExerciseType.SQUAT, null))
        advanceUntilIdle()

        assertEquals(listOf(ExerciseType.SQUAT to null), repository.setGoalCalls.toList())
        assertNull(vm.state.value.goals[ExerciseType.SQUAT])
    }
}
