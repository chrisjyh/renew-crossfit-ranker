package com.eunho.workoutranker.common

import kotlin.test.Test
import kotlin.test.assertEquals

class NumbersTest {

    @Test
    fun format2_rounds_to_two_decimals() {
        assertEquals("45.35", (100.0 / 2.205).format2())
        assertEquals("220.50", (100.0 * 2.205).format2())
        assertEquals("0.00", 0.0.format2())
        assertEquals("1.00", 1.0.format2())
        assertEquals("-1.50", (-1.5).format2())
        assertEquals("0.05", 0.049999.format2())
    }
}
