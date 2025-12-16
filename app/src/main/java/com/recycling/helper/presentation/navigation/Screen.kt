// app/src/main/java/com/recycling/helper/presentation/navigation/Screen.kt
// 화면 라우트 정의

package com.recycling.helper.presentation.navigation

/**
 * 앱 내 화면 라우트
 */
sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Camera : Screen("camera")
    object Analysis : Screen("analysis")
    object Result : Screen("result/{imageUri}") {
        fun createRoute(imageUri: String) = "result/$imageUri"
    }
    object Detail : Screen("detail")
    object Search : Screen("search")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
    object LargeWasteFee : Screen("large_waste_fee")  // 대형폐기물 수수료 기준표
}
