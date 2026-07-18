package com.eunho.workoutranker.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.eunho.workoutranker.db.WorkoutDatabase
import com.eunho.workoutranker.domain.model.CameraCapability
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<SqlDriver> {
        NativeSqliteDriver(WorkoutDatabase.Schema, "workout.db")
    }
    single<CoroutineDispatcher>(ioDispatcherQualifier) { Dispatchers.IO }
    // iOS는 카메라 모션 인식 미지원
    single { CameraCapability(isCameraSupported = false) }
}
