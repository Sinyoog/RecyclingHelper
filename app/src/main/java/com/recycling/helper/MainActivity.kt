// app/src/main/java/com/recycling/helper/MainActivity.kt
// 앱의 메인 액티비티

package com.recycling.helper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.recycling.helper.navigation.AppNavigation
import com.recycling.helper.presentation.AppViewModel
import com.recycling.helper.presentation.theme.RecyclingHelperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 언어 설정 초기화
        com.recycling.helper.data.LanguageManager.init(this)
        
        setContent {
            val context = LocalContext.current
            val prefs = remember { 
                context.getSharedPreferences("app_settings", MODE_PRIVATE) 
            }
            
            // 다크모드 설정 읽기
            var isDarkMode by remember { 
                mutableStateOf(prefs.getBoolean("dark_mode", false)) 
            }
            
            // 설정 변경 감지를 위한 effect
            LaunchedEffect(Unit) {
                // 설정이 변경될 때마다 리컴포지션
            }
            
            RecyclingHelperTheme(darkTheme = isDarkMode) {
                // ViewModel 생성 (Activity 범위에서 공유)
                val appViewModel: AppViewModel = viewModel()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        appViewModel = appViewModel,
                        onThemeChange = { darkMode ->
                            isDarkMode = darkMode
                            prefs.edit().putBoolean("dark_mode", darkMode).apply()
                        }
                    )
                }
            }
        }
    }
}
