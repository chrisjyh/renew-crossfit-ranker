package com.eunho.workoutranker.ui

import androidx.compose.runtime.Composable
import com.eunho.workoutranker.ui.navigation.MainScreen
import com.eunho.workoutranker.ui.theme.WorkOutRankerTheme

/**
 * 공용 앱 루트 (android: MainActivity, ios: MainViewController에서 호출)
 * */
@Composable
fun App() {
    WorkOutRankerTheme {
        MainScreen()
    }
}
