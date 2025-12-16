// app/src/main/java/com/recycling/helper/presentation/result/ExpertResultScreen.kt
// 결과 화면 UI (전문가 모드)

package com.recycling.helper.presentation.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 결과 화면 (전문가 모드)
 * 세부 분류 및 정확도 표시
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertResultScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: () -> Unit,
    onSave: () -> Unit
) {
    // 샘플 데이터 (전문가 모드)
    val detectedItems = remember {
        listOf(
            ExpertDetectedItem("페트병 (플라스틱)", Color(0xFF4FC3F7), 95),
            ExpertDetectedItem("종이 (일반 종이)", Color(0xFFA1887F), 92),
            ExpertDetectedItem("뚜껑 상자 (골판지)", Color(0xFF8D6E63), 98)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "결과 화면 (전문가 모드)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "뒤로가기"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 이미지와 라벨
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                // 촬영된 이미지 (샘플)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.large,
                    color = Color(0xFFE0E0E0)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "촬영된 이미지",
                            color = Color.Gray
                        )
                    }
                }
                
                // 감지된 항목 라벨들 (전문가 모드 - 정확도 포함)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    detectedItems.forEach { item ->
                        ExpertItemLabel(
                            text = item.name,
                            color = item.color,
                            confidence = item.confidence
                        )
                    }
                }
            }
            
            // 버튼들
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 재촬영 버튼
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(
                        text = "재촬영",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 자세히 보기 버튼
                    Button(
                        onClick = onNavigateToDetail,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "자세히 보기",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    // 저장 버튼
                    Button(
                        onClick = onSave,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF757575)
                        )
                    ) {
                        Text(
                            text = "저장",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

/**
 * 전문가 모드 항목 라벨 (정확도 포함)
 */
@Composable
fun ExpertItemLabel(
    text: String,
    color: Color,
    confidence: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.9f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(2.dp))
            
            Text(
                text = "$confidence%",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * 전문가 모드 감지된 항목 데이터 클래스
 */
data class ExpertDetectedItem(
    val name: String,
    val color: Color,
    val confidence: Int
)
