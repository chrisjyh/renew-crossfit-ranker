package com.eunho.workoutranker.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import com.eunho.workoutranker.db.WorkoutDatabase
import com.eunho.workoutranker.domain.model.CameraCapability
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<SqlDriver> {
        AndroidSqliteDriver(WorkoutDatabase.Schema, androidContext(), "workout.db")
    }
    single<CoroutineDispatcher>(ioDispatcherQualifier) { Dispatchers.IO }
    single { CameraCapability(isCameraSupported = true) }
}
