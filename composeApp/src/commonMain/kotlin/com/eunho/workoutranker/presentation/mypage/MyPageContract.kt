package com.eunho.workoutranker.presentation.mypage

import com.eunho.workoutranker.common.format2
import com.eunho.workoutranker.presentation.mvi.SideEffect
import com.eunho.workoutranker.presentation.mvi.UiIntent
import com.eunho.workoutranker.presentation.mvi.UiState

data class MyPageState(
    val lbInput: String = "",
    val kgInput: String = "",
    val nickname: String = "",
    val boxCode: String = "",
) : UiState {
    // lb <-> kg 변환 결과
    val kgResult: String
        get() = lbInput.toDoubleOrNull()?.let { "${(it / 2.205).format2()} kg" } ?: ""
    val lbResult: String
        get() = kgInput.toDoubleOrNull()?.let { "${(it * 2.205).format2()} lb" } ?: ""
}

sealed interface MyPageIntent : UiIntent {
    data class ChangeLbInput(val value: String) : MyPageIntent
    data class ChangeKgInput(val value: String) : MyPageIntent
    data class ChangeNickname(val value: String) : MyPageIntent
    data class ChangeBoxCode(val value: String) : MyPageIntent
}

sealed interface MyPageEffect : SideEffect
