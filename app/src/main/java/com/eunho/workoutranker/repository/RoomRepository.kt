package com.eunho.workoutranker.repository

import com.eunho.workoutranker.common.WorkOutRankerApplication
import com.eunho.workoutranker.common.RoomDataResult
import com.eunho.workoutranker.data.room.RankerDAO
import com.eunho.workoutranker.data.room.RankerRoomDatabase
import com.eunho.workoutranker.data.room.Wod
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

/**
 * Local 데이터 repository
 * */
class RoomRepository(
) {
    private val recordDao: RankerDAO
    init {
        val recordDB = RankerRoomDatabase.getInstance(WorkOutRankerApplication.getRankerApplication())
        recordDao = recordDB.generateDAO()
    }
    /**
     * 개인 와드 등록
     * */
    fun insertWod(wod: Wod){
        recordDao.insertWod(wod)
    }

    /**
     * 개인 와드및 기록 리스트
     * */
    fun findAllPersonalRecord() = flow {
        emit(RoomDataResult.Success(recordDao.findAllPersonalRecord()))
    }.catch { exception -> RoomDataResult.Error(exception) }
}