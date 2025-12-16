package com.recycling.helper.presentation.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recycling.helper.data.local.MultiDetectionRecorder
import com.recycling.helper.data.local.SaveResult
import com.recycling.helper.ml.Detection
import com.recycling.helper.ml.MultiObjectDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 통합 카메라 ViewModel
 * 
 * 다중 객체 탐지 + 자동 통계 저장 (옵션 1: 모든 객체 저장)
 * 
 * 사용법:
 * ```
 * val viewModel: IntegratedCameraViewModel = viewModel()
 * 
 * // 사진 촬영 후
 * viewModel.analyzeImage(imageUri)
 * 
 * // 결과 관찰
 * val detections by viewModel.detections.collectAsState()
 * val message by viewModel.message.collectAsState()
 * ```
 */
class IntegratedCameraViewModel(private val context: Context) : ViewModel() {
    
    private val detector = MultiObjectDetector(context)
    private val recorder = MultiDetectionRecorder(context)
    
    // 탐지된 객체들
    private val _detections = MutableStateFlow<List<Detection>>(emptyList())
    val detections: StateFlow<List<Detection>> = _detections.asStateFlow()
    
    // 분석 중 여부
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()
    
    // 사용자 메시지
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    
    // 마지막 분석 세션 ID
    private val _lastSessionId = MutableStateFlow<String?>(null)
    val lastSessionId: StateFlow<String?> = _lastSessionId.asStateFlow()
    
    /**
     * 이미지 분석 및 자동 저장 (옵션 1: 모든 객체)
     * 
     * 1. 이미지 → Bitmap 변환
     * 2. 다중 객체 탐지
     * 3. 모든 객체를 통계에 자동 저장
     * 4. 결과 반환
     */
    fun analyzeImage(imageUri: Uri) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _message.value = "분석 중..."
            
            try {
                // 1. URI → Bitmap
                val bitmap = loadBitmapFromUri(imageUri)
                
                // 2. 다중 객체 탐지
                val detectedObjects = detector.detectMultipleObjects(bitmap)
                _detections.value = detectedObjects
                
                if (detectedObjects.isEmpty()) {
                    _message.value = "⚠️ 쓰레기를 인식할 수 없습니다"
                    return@launch
                }
                
                // 3. 모든 객체를 통계에 저장 (옵션 1)
                val saveResult = recorder.saveAllDetections(
                    detections = detectedObjects,
                    imageUri = imageUri.toString()
                )
                
                // 4. 결과 메시지
                when (saveResult) {
                    is SaveResult.Success -> {
                        _lastSessionId.value = saveResult.sessionId
                        _message.value = buildSuccessMessage(detectedObjects, saveResult.savedCount)
                        
                        // 콘솔 로그
                        printAnalysisResult(detectedObjects, saveResult)
                    }
                    is SaveResult.Empty -> {
                        _message.value = "⚠️ 탐지된 객체가 없습니다"
                    }
                    else -> {
                        _message.value = "⚠️ 저장 실패"
                    }
                }
                
            } catch (e: Exception) {
                _message.value = "❌ 분석 실패: ${e.message}"
                e.printStackTrace()
            } finally {
                _isAnalyzing.value = false
            }
        }
    }
    
    /**
     * URI에서 Bitmap 로드
     */
    private suspend fun loadBitmapFromUri(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
        BitmapFactory.decodeStream(inputStream).also {
            inputStream?.close()
        }
    }
    
    /**
     * 성공 메시지 생성
     */
    private fun buildSuccessMessage(detections: List<Detection>, savedCount: Int): String {
        val categoryCount = detections.groupBy { it.label }.mapValues { it.value.size }
        
        val categories = categoryCount.entries.joinToString(", ") { (label, itemCount) ->
            "${getCategoryKorean(label)} ${itemCount}개"
        }
        
        return "✅ $categories 인식 완료! (총 ${savedCount}개 기록)"
    }
    
    /**
     * 콘솔 로그 출력
     */
    private fun printAnalysisResult(detections: List<Detection>, result: SaveResult.Success) {
        println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        println("📸 이미지 분석 완료!")
        println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        println("세션 ID: ${result.sessionId}")
        println("탐지 객체: ${detections.size}개")
        println()
        
        val categoryCount = detections.groupBy { it.label }.mapValues { it.value.size }
        categoryCount.entries.sortedByDescending { it.value }.forEach { (label, itemCount) ->
            println("  ${getCategoryKorean(label)}: ${itemCount}개")
        }
        
        println()
        println("상세:")
        detections.forEachIndexed { index, detection ->
            println("  ${index + 1}. ${getCategoryKorean(detection.label)} - ${(detection.confidence * 100).toInt()}%")
        }
        
        println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    }
    
    /**
     * 메시지 초기화
     */
    fun clearMessage() {
        _message.value = null
    }
    
    /**
     * 탐지 결과 초기화
     */
    fun clearDetections() {
        _detections.value = emptyList()
    }
    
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
    
    override fun onCleared() {
        super.onCleared()
        detector.close()
    }
}

// ========================================
// 🎯 사용 예시
// ========================================

/**
 * Composable 화면에서 사용
 */
/*
@Composable
fun IntegratedCameraScreen() {
    val context = LocalContext.current
    val viewModel = remember { IntegratedCameraViewModel(context) }
    
    val detections by viewModel.detections.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val message by viewModel.message.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 카메라 프리뷰
        CameraPreview(
            onImageCaptured = { uri ->
                viewModel.analyzeImage(uri)
            }
        )
        
        // 바운딩 박스 오버레이
        if (detections.isNotEmpty()) {
            DetectionOverlay(
                detections = detections,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // 로딩 표시
        if (isAnalyzing) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        
        // 결과 메시지
        message?.let { msg ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(msg)
            }
        }
    }
}
*/
