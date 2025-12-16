// app/src/main/java/com/recycling/helper/navigation/Navigation.kt
// 앱 네비게이션 (이미지 URI 전달)

package com.recycling.helper.navigation

import android.net.Uri
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.recycling.helper.presentation.AppViewModel
import com.recycling.helper.presentation.main.MainScreen
import com.recycling.helper.presentation.camera.CameraScreen
import com.recycling.helper.presentation.analysis.AnalysisScreen
import com.recycling.helper.presentation.search.SearchScreen
import com.recycling.helper.presentation.statistics.StatisticsScreen
import com.recycling.helper.presentation.settings.SettingsScreen
import com.recycling.helper.presentation.largewaste.LargeWasteFeeScreen
import com.recycling.helper.presentation.navigation.Screen

@Composable
fun AppNavigation(
    appViewModel: AppViewModel,
    onThemeChange: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        // 메인 화면
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.route)
                },
                onNavigateToSearch = {
                    navController.navigate(Screen.Search.route)
                },
                onNavigateToStatistics = {
                    navController.navigate(Screen.Statistics.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        // 카메라 화면
        composable(Screen.Camera.route) {
            CameraScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onImageCaptured = { uri ->
                    capturedImageUri = uri
                    navController.navigate(Screen.Analysis.route) {
                        popUpTo(Screen.Main.route)
                    }
                }
            )
        }
        
        // 분석 화면
        composable(Screen.Analysis.route) {
            AnalysisScreen(
                imageUri = capturedImageUri,
                onComplete = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
        
        // 검색 화면
        composable(Screen.Search.route) {
            SearchScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onItemClick = { item ->
                    navController.popBackStack()
                }
            )
        }
        
        // 통계 화면
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                appViewModel = appViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // 설정 화면
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLargeWasteFee = {
                    navController.navigate(Screen.LargeWasteFee.route)
                },
                onThemeChange = onThemeChange
            )
        }
        
        // 대형폐기물 수수료 기준표 화면
        composable(Screen.LargeWasteFee.route) {
            LargeWasteFeeScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
