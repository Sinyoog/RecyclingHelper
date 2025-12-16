package com.recycling.helper.presentation.camera

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recycling.helper.ml.Detection
import com.recycling.helper.ml.MultiObjectDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 다중 객체 탐지 화면 예시
 * 
 * 실시간 카메라 프리뷰 위에 바운딩 박스를 표시하고
 * 화면 하단에 탐지 결과를 요약해서 보여줍니다.
 */
@Composable
fun MultiObjectDetectionScreen(
    viewModel: MultiObjectDetectionViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val detections by viewModel.detections.collectAsState()
    val isDetecting by viewModel.isDetecting.collectAsState()
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 카메라 프리뷰 (기존 CameraPreview 사용)
        // CameraPreview(
        //     onImageCaptured = { bitmap ->
        //         viewModel.detectObjects(bitmap)
        //     }
        // )
        
        // 2. 탐지 결과 오버레이 (바운딩 박스)
        DetectionOverlay(
            detections = detections,
            modifier = Modifier.fillMaxSize()
        )
        
        // 3. 화면 하단 - 탐지 결과 요약
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            if (detections.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black.copy(alpha = 0.7f)
                    )
                ) {
                    DetectionSummaryCard(detections = detections)
                }
            }
            
            // 4. 촬영 버튼
            Button(
                onClick = { viewModel.startContinuousDetection() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = !isDetecting
            ) {
                Text(
                    text = if (isDetecting) "분석 중..." else "실시간 분석 시작"
                )
            }
        }
        
        // 5. 로딩 표시
        if (isDetecting) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

/**
 * 다중 객체 탐지 ViewModel
 */
class MultiObjectDetectionViewModel : ViewModel() {
    
    private val _detections = MutableStateFlow<List<Detection>>(emptyList())
    val detections: StateFlow<List<Detection>> = _detections
    
    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting
    
    private var detector: MultiObjectDetector? = null
    
    /**
     * Context를 받아서 Detector 초기화
     */
    fun initDetector(context: android.content.Context) {
        detector = MultiObjectDetector(context)
    }
    
    /**
     * 단일 이미지에서 객체 탐지
     */
    fun detectObjects(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            _isDetecting.value = true
            
            try {
                val results = detector?.detectMultipleObjects(bitmap) ?: emptyList()
                _detections.value = results
                
                println("✅ 탐지 완료: ${results.size}개 객체 발견")
                results.forEach { detection ->
                    println("   - ${detection.label}: ${(detection.confidence * 100).toInt()}%")
                }
            } catch (e: Exception) {
                println("❌ 탐지 실패: ${e.message}")
                _detections.value = emptyList()
            } finally {
                _isDetecting.value = false
            }
        }
    }
    
    /**
     * 실시간 연속 탐지 시작
     * (카메라 프레임마다 객체 탐지)
     */
    fun startContinuousDetection() {
        _isDetecting.value = true
        // 카메라 프레임 콜백과 연동하여 구현
        // 실제로는 CameraX의 ImageAnalysis와 결합
    }
    
    /**
     * 탐지 중지
     */
    fun stopDetection() {
        _isDetecting.value = false
    }
    
    override fun onCleared() {
        super.onCleared()
        detector?.close()
    }
}

// ========================================
// 🎯 사용 예시 코드
// ========================================

/**
 * Example 1: 단일 이미지 분석
 */
fun exampleSingleImageDetection(bitmap: Bitmap, context: android.content.Context) {
    val detector = MultiObjectDetector(context)
    
    kotlinx.coroutines.runBlocking {
        val detections = detector.detectMultipleObjects(bitmap)
        
        println("탐지된 객체: ${detections.size}개")
        detections.forEach { detection ->
            println("""
                라벨: ${detection.label}
                위치: (${detection.box.left}, ${detection.box.top})
                크기: ${detection.box.width()} x ${detection.box.height()}
                신뢰도: ${detection.confidence}
            """.trimIndent())
        }
    }
    
    detector.close()
}

/**
 * Example 2: Composable에서 사용
 */
@Composable
fun ExampleDetectionUsage() {
    val context = LocalContext.current
    var detections by remember { mutableStateOf<List<Detection>>(emptyList()) }
    val detector = remember { MultiObjectDetector(context) }
    
    LaunchedEffect(Unit) {
        // 예시 이미지로 테스트
        // val bitmap = ... 
        // detections = detector.detectMultipleObjects(bitmap)
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 이미지 표시
        // Image(...)
        
        // 바운딩 박스 오버레이
        DetectionOverlay(
            detections = detections,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Example 3: 결과 통계 (count 변수 없이!)
 */
fun printDetectionStatistics(detections: List<Detection>) {
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    println("📊 탐지 결과 통계")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    println("총 객체 수: ${detections.size}개")
    println()
    
    // 카테고리별 집계 (entry 사용!)
    val categoryGroups = detections.groupBy { it.label }
    
    println("카테고리별 분포:")
    categoryGroups.entries
        .sortedByDescending { it.value.size }
        .forEach { entry ->
            println("  - ${entry.key}: ${entry.value.size}개")
        }
    println()
    
    // 평균 신뢰도
    val avgConfidence = detections.map { it.confidence }.average()
    println("평균 신뢰도: ${(avgConfidence * 100).toInt()}%")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
}
