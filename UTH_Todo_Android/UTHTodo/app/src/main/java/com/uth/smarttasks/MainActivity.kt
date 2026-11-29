package com.uth.smarttasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.uth.smarttasks.data.repository.AuthRepository
import com.uth.smarttasks.ui.components.MainScaffold
import com.uth.smarttasks.ui.navigation.Routes
import com.uth.smarttasks.ui.screens.add.AddTaskScreen
import com.uth.smarttasks.ui.screens.detail.DetailScreen
import com.uth.smarttasks.ui.screens.home.HomeScreen
import com.uth.smarttasks.ui.screens.list.ListScreen
import com.uth.smarttasks.ui.screens.login.LoginScreen
import com.uth.smarttasks.ui.screens.notification.NotificationScreen
import com.uth.smarttasks.ui.screens.profile.ProfileScreen
import com.uth.smarttasks.ui.theme.UthSmartTasksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UthSmartTasksTheme {
                UthApp()
            }
        }
    }
}

/**
 * Toàn bộ các màn hình (Đăng nhập, Trang chủ, Danh sách, Thông báo, Hồ sơ,
 * Thêm mới, Chi tiết) được gắn chung vào MỘT NavHost => chung 1 ứng dụng
 * duy nhất, dùng chung dữ liệu từ TaskRepository / AuthRepository.
 */
@Composable
fun UthApp() {
    val navController = rememberNavController()
    val currentUser by AuthRepository.currentUser.collectAsState()
    val isGuest by AuthRepository.isGuest.collectAsState()
    val isLoggedIn = currentUser != null || isGuest

    val startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(Routes.HOME) {
            WithBottomBar(navController, Routes.HOME) { padding ->
                HomeScreen(
                    padding = padding,
                    onOpenTask = { id -> navController.navigate(Routes.detail(id)) },
                    onSeeAll = {
                        navController.navigate(Routes.LIST) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }
        }

        composable(Routes.LIST) {
            WithBottomBar(navController, Routes.LIST) { padding ->
                ListScreen(
                    padding = padding,
                    onOpenTask = { id -> navController.navigate(Routes.detail(id)) }
                )
            }
        }

        composable(Routes.NOTIFICATIONS) {
            WithBottomBar(navController, Routes.NOTIFICATIONS) { padding ->
                NotificationScreen(
                    padding = padding,
                    onAddTask = { navController.navigate(Routes.ADD_TASK) }
                )
            }
        }

        composable(Routes.PROFILE) {
            WithBottomBar(navController, Routes.PROFILE) { padding ->
                ProfileScreen(
                    padding = padding,
                    onSignedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Routes.ADD_TASK) {
            AddTaskScreen(
                onCancel = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
            DetailScreen(taskId = taskId, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun WithBottomBar(
    navController: NavHostController,
    currentRoute: String,
    content: @Composable (PaddingValues) -> Unit
) {
    MainScaffold(
        currentRoute = currentRoute,
        onTabSelected = { route ->
            if (route != currentRoute) {
                navController.navigate(route) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        onAddClick = { navController.navigate(Routes.ADD_TASK) },
        content = content
    )
}
