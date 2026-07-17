package com.eunho.crossfitranker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.eunho.crossfitranker.ui.navigation.MainScreen
import com.eunho.crossfitranker.ui.theme.CrossfitRankerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CrossfitRankerTheme {
                MainScreen()
            }
        }
    }
}
