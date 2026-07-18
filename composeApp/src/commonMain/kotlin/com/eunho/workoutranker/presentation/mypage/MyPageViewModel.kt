package com.eunho.workoutranker.presentation.mypage

import com.eunho.workoutranker.presentation.mvi.BaseViewModel

/**
 * 마이 페이지 뷰모델
 * */
class MyPageViewModel : BaseViewModel<MyPageState, MyPageIntent, MyPageEffect>(MyPageState()) {

    override fun onIntent(intent: MyPageIntent) {
        when (intent) {
            is MyPageIntent.ChangeLbInput -> reduce { copy(lbInput = intent.value) }
            is MyPageIntent.ChangeKgInput -> reduce { copy(kgInput = intent.value) }
            is MyPageIntent.ChangeNickname -> reduce { copy(nickname = intent.value) }
            is MyPageIntent.ChangeBoxCode -> reduce { copy(boxCode = intent.value) }
        }
    }
}
