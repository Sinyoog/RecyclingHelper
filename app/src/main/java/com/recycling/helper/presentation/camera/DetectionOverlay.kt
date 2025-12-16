package com.recycling.helper.presentation.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recycling.helper.ml.Detection

/**
 * 실시간 객체 탐지 오버레이
 * 
 * 카메라 프리뷰 위에 바운딩 박스와 라벨을 그립니다.
 * 
 * 사용 예시:
 * ```
 * Box {
 *     CameraPreview()
 *     DetectionOverlay(detections = detectionList)
 * }
 * ```
 */
@Composable
fun DetectionOverlay(
    detections: List<Detection>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    
    Canvas(modifier = modifier.fillMaxSize()) {
        detections.forEach { detection ->
            // 바운딩 박스 색상 (카테고리별 다른 색)
            val boxColor = getCategoryColor(detection.label)
            
            // 바운딩 박스 그리기
            drawRect(
                color = boxColor,
                topLeft = Offset(detection.box.left, detection.box.top),
                size = Size(
                    detection.box.width(),
                    detection.box.height()
                ),
                style = Stroke(width = 8f)
            )
            
            // 라벨 배경 그리기
            val labelText = "${getCategoryKorean(detection.label)} ${(detection.confidence * 100).toInt()}%"
            val textLayoutResult = textMeasurer.measure(
                text = labelText,
                style = TextStyle(fontSize = 16.sp)
            )
            
            val labelPadding = 8f
            val labelWidth = textLayoutResult.size.width + labelPadding * 2
            val labelHeight = textLayoutResult.size.height + labelPadding * 2
            
            // 라벨 배경 (반투명 박스)
            drawRect(
                color = boxColor.copy(alpha = 0.8f),
                topLeft = Offset(
                    detection.box.left,
                    (detection.box.top - labelHeight).coerceAtLeast(0f)
                ),
                size = Size(labelWidth, labelHeight)
            )
            
            // 라벨 텍스트 그리기
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = Offset(
                    detection.box.left + labelPadding,
                    (detection.box.top - labelHeight + labelPadding).coerceAtLeast(labelPadding)
                ),
                color = Color.White
            )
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
 * 영어 라벨을 한국어로 변환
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
 * 탐지 결과 요약 카드
 * 
 * 화면 하단에 탐지된 객체들의 요약을 표시합니다.
 */
@Composable
fun DetectionSummaryCard(
    detections: List<Detection>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "탐지된 객체: ${detections.size}개",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        detections.forEachIndexed { index, detection ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${index + 1}. ${getCategoryKorean(detection.label)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                
                Text(
                    text = "${(detection.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = getCategoryColor(detection.label)
                )
            }
        }
    }
}
