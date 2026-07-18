package com.eunho.workoutranker.di

import com.eunho.workoutranker.data.local.WorkoutLocalDataSource
import com.eunho.workoutranker.data.repository.WorkoutRepositoryImpl
import com.eunho.workoutranker.db.WorkoutDatabase
import com.eunho.workoutranker.domain.repository.WorkoutRepository
import com.eunho.workoutranker.domain.usecase.AddWorkoutSessionUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseGoalsUseCase
import com.eunho.workoutranker.domain.usecase.GetExerciseSummariesUseCase
import com.eunho.workoutranker.domain.usecase.GetRecentSessionsUseCase
import com.eunho.workoutranker.domain.usecase.SetExerciseGoalUseCase
import com.eunho.workoutranker.presentation.dashboard.DashboardViewModel
import com.eunho.workoutranker.presentation.mypage.MyPageViewModel
import com.eunho.workoutranker.presentation.workout.WorkoutSessionViewModel
import com.eunho.workoutranker.presentation.workout.WorkoutViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dataModule = module {
    single { WorkoutDatabase(get()) }
    single { WorkoutLocalDataSource(get(), get(ioDispatcherQualifier)) }
    single<WorkoutRepository> { WorkoutRepositoryImpl(get()) }
}

val domainModule = module {
    factoryOf(::GetExerciseSummariesUseCase)
    factoryOf(::GetRecentSessionsUseCase)
    factoryOf(::AddWorkoutSessionUseCase)
    factoryOf(::GetExerciseGoalsUseCase)
    factoryOf(::SetExerciseGoalUseCase)
}

val presentationModule = module {
    viewModelOf(::DashboardViewModel)
    viewModelOf(::WorkoutViewModel)
    viewModelOf(::WorkoutSessionViewModel)
    viewModelOf(::MyPageViewModel)
}
