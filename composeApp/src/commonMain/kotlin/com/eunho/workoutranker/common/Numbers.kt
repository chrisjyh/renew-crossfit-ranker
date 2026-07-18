package com.eunho.workoutranker.common

import kotlin.math.absoluteValue
import kotlin.math.roundToInt

/**
 * 소수점 둘째 자리 문자열 ("%.2f" 대응, KMP 공용)
 */
fun Double.format2(): String {
    val scaled = (this * 100).roundToInt()
    val sign = if (scaled < 0) "-" else ""
    val abs = scaled.absoluteValue
    return "$sign${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
}
