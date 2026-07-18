package com.eunho.workoutranker.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 화면 상태
 * */
interface UiState

/**
 * 사용자 액션
 * */
interface UiIntent

/**
 * 일회성 이벤트 (스낵바, 네비게이션 등)
 * */
interface SideEffect

/**
 * MVI 공용 뷰모델
 * state: 단일 상태 스트림 / onIntent: 액션 진입점 / effect: 일회성 이벤트 채널
 * */
abstract class BaseViewModel<S : UiState, I : UiIntent, E : SideEffect>(
    initialState: S,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effect = Channel<E>(Channel.BUFFERED)
    val effect: Flow<E> = _effect.receiveAsFlow()

    abstract fun onIntent(intent: I)

    protected val currentState: S
        get() = _state.value

    protected fun reduce(reducer: S.() -> S) {
        _state.update(reducer)
    }

    protected fun postEffect(effect: E) {
        viewModelScope.launch { _effect.send(effect) }
    }

    /**
     * flow의 각 값을 상태로 환원하며 수집 (반응형 데이터 구독용)
     * */
    protected fun <T> Flow<T>.collectIntoState(reducer: S.(T) -> S) {
        viewModelScope.launch {
            collect { value -> reduce { reducer(value) } }
        }
    }
}
