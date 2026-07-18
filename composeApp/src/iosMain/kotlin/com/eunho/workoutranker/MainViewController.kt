package com.eunho.workoutranker

import androidx.compose.ui.window.ComposeUIViewController
import com.eunho.workoutranker.di.initKoin
import com.eunho.workoutranker.ui.App
import platform.UIKit.UIViewController

/**
 * iOS 진입점 (iosApp의 ContentView가 호출)
 * */
fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = { initKoin() }
) {
    App()
}
