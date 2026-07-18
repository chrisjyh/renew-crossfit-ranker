package com.eunho.workoutranker.common

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

private val dateTimeFormat = LocalDateTime.Format {
    year(); char('-'); monthNumber(); char('-'); dayOfMonth()
    char(' ')
    hour(); char(':'); minute(); char(':'); second()
}

/**
 * 현재 시간과 날짜 반환
 * 형식: 2024-02-01 17:56:41
 */
fun getCurrentDateTimeAsString(): String =
    dateTimeFormat.format(
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    )
