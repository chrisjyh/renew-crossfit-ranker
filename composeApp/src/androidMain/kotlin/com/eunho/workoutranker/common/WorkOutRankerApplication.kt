package com.eunho.workoutranker.common

import android.app.Application
import com.eunho.workoutranker.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

/**
 * 가장 먼저 실행됨
 * */
class WorkOutRankerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@WorkOutRankerApplication)
        }
    }
}
