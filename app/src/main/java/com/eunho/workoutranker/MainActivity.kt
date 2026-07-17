package com.eunho.workoutranker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.eunho.workoutranker.ui.navigation.MainScreen
import com.eunho.workoutranker.ui.theme.WorkOutRankerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WorkOutRankerTheme {
                MainScreen()
            }
        }
    }
}
