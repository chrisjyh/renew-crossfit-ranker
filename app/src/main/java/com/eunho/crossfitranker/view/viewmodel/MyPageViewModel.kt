package com.eunho.crossfitranker.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eunho.crossfitranker.common.ioDispatchers
import com.eunho.crossfitranker.data.firebase.FirebaseManger
import com.eunho.crossfitranker.data.firebase.WodRecordTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


/**
 * 마이 페이지 뷰모델
 * */
class MyPageViewModel: ViewModel(){
    private val firebaseManager by lazy {
        FirebaseManger()
    }
    private val _joinWodList = MutableStateFlow<List<WodRecordTitle>>(emptyList())
    val joinWodList = _joinWodList.asStateFlow()

    fun personalWodListData(){
        viewModelScope.launch {
            val wodList = withContext(ioDispatchers.coroutineContext){
                firebaseManager.joinedAllWod()
            }
            _joinWodList.value = wodList
        }
    }
}
