package com.recycling.helper.presentation.result

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.recycling.helper.ml.Detection
import com.recycling.helper.ml.MultiObjectDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 다중 객체 탐지 결과 화면
 * 
 * 실제 AI 분석 결과를 표시합니다!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiObjectResultScreen(
    imageUri: Uri?,
    onNavigateBack: () -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    var detections by remember { mutableStateOf<List<Detection>>(emptyList()) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isAnalyzing by remember { mutableStateOf(true) }
    
    // 이미지 로드 및 분석
    LaunchedEffect(imageUri) {
        if (imageUri != null) {
            try {
                // 1. URI → Bitmap
                bitmap = withContext(Dispatchers.IO) {
                    val inputStream = context.contentResolver.openInputStream(imageUri)
                    android.graphics.BitmapFactory.decodeStream(inputStream).also {
                        inputStream?.close()
                    }
                }
                
                // 2. 다중 객체 탐지
                bitmap?.let { bmp ->
                    val detector = MultiObjectDetector(context)
                    detections = detector.detectMultipleObjects(bmp)
                    detector.close()
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isAnalyzing = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "분석 완료!",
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
        if (isAnalyzing) {
            // 로딩 중
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text("AI 분석 중...")
                }
            }
        } else {
            // 결과 표시
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // 이미지 + 바운딩 박스
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    // 원본 이미지
                    bitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "분석된 이미지",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                    
                    // 바운딩 박스 + 라벨
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        detections.forEach { detection ->
                            val boxColor = getCategoryColor(detection.label)
                            
                            // 바운딩 박스
                            drawRect(
                                color = boxColor,
                                topLeft = Offset(detection.box.left, detection.box.top),
                                size = Size(
                                    detection.box.width(),
                                    detection.box.height()
                                ),
                                style = Stroke(width = 8f)
                            )
                            
                            // 라벨 배경
                            val labelText = "${getCategoryKorean(detection.label)} ${(detection.confidence * 100).toInt()}%"
                            val labelHeight = 50f
                            
                            drawRect(
                                color = boxColor.copy(alpha = 0.9f),
                                topLeft = Offset(
                                    detection.box.left,
                                    (detection.box.top - labelHeight).coerceAtLeast(0f)
                                ),
                                size = Size(250f, labelHeight)
                            )
                        }
                    }
                    
                    // 라벨 텍스트
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        detections.forEach { detection ->
                            ItemLabel(
                                text = "${getCategoryKorean(detection.label)} ${(detection.confidence * 100).toInt()}%",
                                color = getCategoryColor(detection.label)
                            )
                        }
                    }
                }
                
                // 결과 요약
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "탐지된 객체: ${detections.size}개",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // 카테고리별 개수
                        val categoryGroups = detections.groupBy { it.label }
                        categoryGroups.entries.forEach { entry ->
                            Text(
                                text = "${getCategoryKorean(entry.key)}: ${entry.value.size}개",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 버튼들
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 재촬영 버튼
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text(
                            text = "재촬영",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    // 저장 버튼
                    Button(
                        onClick = {
                            // 여기서 통계 저장!
                            onSave()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text(
                            text = "저장 (${detections.size}개)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

/**
 * 카테고리별 색상
 */
private fun getCategoryColor(label: String): Color {
    return when (label) {
        "cardboard" -> Color(0xFF8B4513)  // 갈색
        "glass" -> Color(0xFF00CED1)      // 청록색
        "metal" -> Color(0xFFC0C0C0)      // 은색
        "paper" -> Color(0xFFFFD700)      // 금색
        "plastic" -> Color(0xFF1E90FF)    // 파란색
        "trash" -> Color(0xFFFF6347)      // 빨간색
        else -> Color.Gray
    }
}

/**
 * 영어 → 한국어
 */
private fun getCategoryKorean(label: String): String {
    return when (label) {
        "cardboard" -> "골판지"
        "glass" -> "유리"
        "metal" -> "금속"
        "paper" -> "종이"
        "plastic" -> "플라스틱"
        "trash" -> "일반쓰레기"
        else -> "알수없음"
    }
}

/**
 * 라벨 컴포넌트
 */
@Composable
private fun ItemLabel(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.9f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
