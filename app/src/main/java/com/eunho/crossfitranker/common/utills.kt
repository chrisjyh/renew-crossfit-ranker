package com.eunho.crossfitranker.common

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 현재 시간과 날짜 반환
 * 형식: 2024-02-01 17:56:41
 */
@SuppressLint("NewApi")
fun getCurrentDateTimeAsString(): String {
    val now = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern(FORMATDATE)
    return now.format(formatter)
}

/**
 * 토스트 메세지
 * */
fun commonToast(context: Context, message: Int) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
