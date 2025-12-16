// app/src/main/java/com/recycling/helper/presentation/theme/Theme.kt
// 앱 테마 정의

package com.recycling.helper.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6FA96F),
    secondary = Color(0xFF8FBE8F),
    tertiary = Color(0xFF5A8E5A),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FBE8F),
    secondary = Color(0xFF6FA96F),
    tertiary = Color(0xFF5A8E5A),
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF2B2B2B),
    onPrimary = Color(0xFF003919),
    onSecondary = Color(0xFF003919),
    onTertiary = Color(0xFF003919),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5)
)

@Composable
fun RecyclingHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
