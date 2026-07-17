package com.eunho.crossfitranker.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eunho.crossfitranker.common.EMPTY
import com.eunho.crossfitranker.common.FAIL
import com.eunho.crossfitranker.common.SUCCESS
import com.eunho.crossfitranker.common.USER
import com.eunho.crossfitranker.common.getCurrentDateTimeAsString
import com.eunho.crossfitranker.data.firebase.FirebaseManger
import com.eunho.crossfitranker.data.firebase.RecordInsertForm
import com.eunho.crossfitranker.data.firebase.WodInsertForm
import com.eunho.crossfitranker.data.firebase.WodRankingRecord
import com.eunho.crossfitranker.data.firebase.WodRecordTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * home > wod,free 탭 뷰모델
 * */
class HomeWodViewModel: ViewModel(){

    private val firebaseManager by lazy {
        FirebaseManger()
    }
    // wod tab 와드 리스트
    private val _wodList = MutableStateFlow<List<WodRecordTitle>>(emptyList())
    val wodList = _wodList.asStateFlow()

    // free tab 와드 리스트
    private val _freeList = MutableStateFlow<List<WodRecordTitle>>(emptyList())
    val freeList = _freeList.asStateFlow()

    // 와드 상세 보기 랭킹
    private val _rankingRecord = MutableStateFlow<List<WodRankingRecord>>(emptyList())
    val rankingRecord = _rankingRecord.asStateFlow()

    // 와드 상세 정보
    private val _wodDetail = MutableStateFlow<WodInsertForm?>(null)
    val wodDetail = _wodDetail.asStateFlow()

    /**
     * wod tab 와드 리스트
     * */
    fun wodListData(){
        viewModelScope.launch {
            _wodList.value = firebaseManager.boxAllWod()
        }
    }

    /**
     * 와드 상세 보기의 랭킹 표기
     * */
    fun getRecordRanking(wodId:String){
        viewModelScope.launch {
            _rankingRecord.value = firebaseManager.getRecordRanking(wodId)
        }
    }

    /**
     * 와드 검색
     * */
    fun searchWods(query: String){
        viewModelScope.launch {
            _wodList.value = firebaseManager.searchWod(query)
        }
    }

    /**
     * free tab 와드 리스트
     * */
    fun freeListData(){
        viewModelScope.launch {
            _freeList.value = firebaseManager.freeAllWod()
        }
    }

    /**
     * 와드 상세 정보 조회
     * */
    fun loadWodDetail(wodId: String){
        viewModelScope.launch {
            _wodDetail.value = firebaseManager.getWodInfo(wodId)
        }
    }

    /**
     * 상세 보기 종료 시 상태 초기화
     * */
    fun clearWodDetail(){
        _wodDetail.value = null
        _rankingRecord.value = emptyList()
    }

    /**
     * 와드 등록
     * */
    fun insertWod(wodInfo: WodInsertForm, onSuccess: () -> Unit){
        viewModelScope.launch {
            val documentId = runCatching { firebaseManager.insertWod(wodInfo) }.getOrDefault("")
            if (documentId.isNotEmpty()){
                wodListData()
                freeListData()
                onSuccess()
            }
        }
    }

    /**
     * 와드 기록 등록
     * */
    fun insertRecord(record: String, wodId: String, onResult: (String) -> Unit){
        if(record.isEmpty()){
            onResult(EMPTY)
            return
        }
        viewModelScope.launch {
            val documentId = runCatching {
                firebaseManager.insertRecord(
                    RecordInsertForm(
                        record = record,
                        wodId = wodId,
                        userId = USER,
                        regDate = getCurrentDateTimeAsString()
                    )
                )
            }.getOrDefault("")

            if(documentId.isEmpty()){
                onResult(FAIL)
            } else {
                wodListData()
                getRecordRanking(wodId)
                onResult(SUCCESS)
            }
        }
    }
}
