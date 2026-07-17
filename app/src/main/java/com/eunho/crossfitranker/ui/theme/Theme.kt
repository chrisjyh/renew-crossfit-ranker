package com.eunho.crossfitranker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 다크 전용 앱 (기존 Theme.Material3.Dark 대응)
private val DarkScheme = darkColorScheme(
    primary = PrimaryGreen,
    secondary = PrimaryGreenWhite,
    tertiary = Primary3,
    background = DarkPrimary,
    surface = DarkPrimary,
    surfaceVariant = DarkPrimary03,
    onSurfaceVariant = Color(0xFFDDDDDD),
)

@Composable
fun CrossfitRankerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = Typography,
        content = content
    )
}
