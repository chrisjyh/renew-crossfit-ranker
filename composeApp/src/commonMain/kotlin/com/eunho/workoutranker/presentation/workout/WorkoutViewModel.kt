package com.eunho.workoutranker.presentation.workout

import androidx.lifecycle.viewModelScope
import com.eunho.workoutranker.domain.model.CameraCapability
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.domain.usecase.SetExerciseGoalUseCase
import com.eunho.workoutranker.presentation.mvi.BaseViewModel
import kotlinx.coroutines.launch

/**
 * 운동 탭 뷰모델 — 종목 선택/목표 설정 후 카메라 측정 화면으로 이동
 * 카메라 미지원 플랫폼(iOS)에서는 안내만 표기
 * */
class WorkoutViewModel(
    capability: CameraCapability,
    getExerciseGoals: GetExerciseGoalsUseCase,
    private val setExerciseGoal: SetExerciseGoalUseCase,
) : BaseViewModel<WorkoutState, WorkoutIntent, WorkoutEffect>(
    WorkoutState(isCameraSupported = capability.isCameraSupported)
) {

    init {
        getExerciseGoals().collectIntoState { copy(goals = it) }
    }

    override fun onIntent(intent: WorkoutIntent) {
        when (intent) {
            is WorkoutIntent.SelectExercise -> postEffect(
                if (currentState.isCameraSupported) {
                    WorkoutEffect.NavigateToCamera(intent.type)
                } else {
                    WorkoutEffect.ShowNotSupported
                }
            )
            is WorkoutIntent.OpenGoalDialog -> reduce { copy(editingGoalFor = intent.type) }
            WorkoutIntent.DismissGoalDialog -> reduce { copy(editingGoalFor = null) }
            is WorkoutIntent.SaveGoal -> {
                reduce { copy(editingGoalFor = null) }
                viewModelScope.launch { setExerciseGoal(intent.type, intent.target) }
            }
        }
    }
}
