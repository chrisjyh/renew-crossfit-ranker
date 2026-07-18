package com.eunho.workoutranker.common

import kotlin.test.Test
import kotlin.test.assertTrue

class DateTimeTest {

    @Test
    fun current_date_time_matches_expected_format() {
        val value = getCurrentDateTimeAsString()
        // 형식: 2024-02-01 17:56:41
        val pattern = Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}""")
        assertTrue(pattern.matches(value), "unexpected format: $value")
    }
}
