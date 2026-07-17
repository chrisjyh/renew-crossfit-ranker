package com.eunho.workoutranker.common

import android.app.Application
import com.eunho.workoutranker.data.room.RankerRoomDatabase

/**
 * 가장 먼저 실행됨
 * */
class WorkOutRankerApplication: Application(){
    override fun onCreate() {
        super.onCreate()
        application = this
        RankerRoomDatabase.getInstance(this)
    }
    companion object{
        private lateinit var application: Application
        fun getRankerApplication() = application
    }
}