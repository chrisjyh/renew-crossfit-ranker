package com.eunho.crossfitranker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.common.CHALLENGE
import com.eunho.crossfitranker.common.HOME
import com.eunho.crossfitranker.common.MYPAGE
import com.eunho.crossfitranker.ui.screen.challenge.ChallengeCameraScreen
import com.eunho.crossfitranker.ui.screen.challenge.ChallengeScreen
import com.eunho.crossfitranker.ui.screen.home.HomeScreen
import com.eunho.crossfitranker.ui.screen.mypage.MyPageScreen

const val CHALLENGE_CAMERA = "challenge_camera"

/**
 * 하단 네비게이션 항목
 * */
private data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val iconRes: Int
)

private val bottomNavItems = listOf(
    BottomNavItem(HOME, R.string.title_home, R.drawable.ic_baseline_home_24),
    BottomNavItem(CHALLENGE, R.string.title_challenge, R.drawable.ic_challenge),
    BottomNavItem(MYPAGE, R.string.title_mypage, R.drawable.ic_mypage)
)

/**
 * 앱 전체 화면 구조
 * 하단 네비게이션 + NavHost
 * */
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // 카메라 화면에서는 하단 바 숨김
            if (currentRoute != CHALLENGE_CAMERA) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route ||
                                (item.route == CHALLENGE && currentRoute == CHALLENGE_CAMERA),
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(item.iconRes),
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(text = stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(HOME) {
                HomeScreen()
            }
            composable(CHALLENGE) {
                ChallengeScreen(
                    onStartSquat = { navController.navigate(CHALLENGE_CAMERA) }
                )
            }
            composable(CHALLENGE_CAMERA) {
                ChallengeCameraScreen()
            }
            composable(MYPAGE) {
                MyPageScreen()
            }
        }
    }
}
