package com.eunho.workoutranker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.ic_baseline_home_24
import com.eunho.workoutranker.resources.ic_challenge
import com.eunho.workoutranker.resources.ic_mypage
import com.eunho.workoutranker.resources.title_dashboard
import com.eunho.workoutranker.resources.title_mypage
import com.eunho.workoutranker.resources.title_workout
import com.eunho.workoutranker.resources.workout_saved
import com.eunho.workoutranker.ui.screen.dashboard.DashboardScreen
import com.eunho.workoutranker.ui.screen.mypage.MyPageScreen
import com.eunho.workoutranker.ui.screen.workout.WorkoutCameraScreen
import com.eunho.workoutranker.ui.screen.workout.WorkoutScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 하단 네비게이션 항목
 * */
private data class BottomNavItem(
    val route: String,
    val labelRes: StringResource,
    val iconRes: DrawableResource
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, Res.string.title_dashboard, Res.drawable.ic_baseline_home_24),
    BottomNavItem(Routes.WORKOUT, Res.string.title_workout, Res.drawable.ic_challenge),
    BottomNavItem(Routes.MYPAGE, Res.string.title_mypage, Res.drawable.ic_mypage)
)

private fun isCameraRoute(route: String?) = route?.startsWith("workout_camera") == true

/**
 * 앱 전체 화면 구조
 * 하단 네비게이션 + NavHost + 공용 스낵바
 * */
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // 카메라 화면에서는 하단 바 숨김
            if (!isCameraRoute(currentRoute)) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route ||
                                (item.route == Routes.WORKOUT && isCameraRoute(currentRoute)),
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
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen()
            }
            composable(Routes.WORKOUT) {
                WorkoutScreen(
                    snackbarHostState = snackbarHostState,
                    onStartExercise = { navController.navigate(Routes.workoutCamera(it)) }
                )
            }
            composable(
                route = Routes.WORKOUT_CAMERA,
                arguments = listOf(navArgument("exerciseType") { type = NavType.StringType })
            ) { entry ->
                val typeName = entry.savedStateHandle.get<String>("exerciseType")
                val exerciseType = ExerciseType.entries.firstOrNull { it.name == typeName }
                    ?: ExerciseType.SQUAT
                WorkoutCameraScreen(
                    exerciseType = exerciseType,
                    onFinish = { saved ->
                        if (saved) {
                            scope.launch { snackbarHostState.showSnackbar(getString(Res.string.workout_saved)) }
                        }
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.MYPAGE) {
                MyPageScreen()
            }
        }
    }
}
