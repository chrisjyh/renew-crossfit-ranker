package com.eunho.workoutranker.presentation.mypage

import kotlin.test.Test
import kotlin.test.assertEquals

class MyPageStateTest {

    @Test
    fun lb_input_converts_to_kg() {
        val state = MyPageState(lbInput = "100")
        assertEquals("45.35 kg", state.kgResult)
    }

    @Test
    fun kg_input_converts_to_lb() {
        val state = MyPageState(kgInput = "100")
        assertEquals("220.50 lb", state.lbResult)
    }

    @Test
    fun non_numeric_input_yields_empty_result() {
        val state = MyPageState(lbInput = "abc", kgInput = "")
        assertEquals("", state.kgResult)
        assertEquals("", state.lbResult)
    }
}
