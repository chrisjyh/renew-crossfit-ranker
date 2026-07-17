package com.eunho.workoutranker.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eunho.workoutranker.common.RoomDataResult
import com.eunho.workoutranker.common.ioDispatchers
import com.eunho.workoutranker.data.room.PersonalRecord
import com.eunho.workoutranker.data.room.Wod
import com.eunho.workoutranker.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * home > personal 전용 view model
 * */
class HomePersonalViewModel: ViewModel(){

    private val repository: RoomRepository by lazy {
        RoomRepository()
    }

    private var _personalRecord = MutableStateFlow<RoomDataResult<List<PersonalRecord>>>(RoomDataResult.NoConstructor)
    val personalRecordList = _personalRecord.asStateFlow()

    // 개인 와드 리스트
    fun findAllWodList() = viewModelScope.launch {
        withContext(ioDispatchers.coroutineContext) {
            repository.findAllPersonalRecord().collect {
                _personalRecord.value = it
            }
        }
    }
    fun insertRecord(wod: Wod) {
        viewModelScope.launch {
            withContext(ioDispatchers.coroutineContext) {
                repository.insertWod(wod)
            }
            findAllWodList()
        }
    }


}