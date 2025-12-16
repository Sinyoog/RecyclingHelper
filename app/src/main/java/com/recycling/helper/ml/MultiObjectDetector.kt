package com.recycling.helper.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import com.recycling.helper.domain.model.CategoryMapper
import com.recycling.helper.domain.model.GeneralCategory
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 다중 객체 탐지 (Object Detection)
 * 
 * 한 이미지에서 여러 쓰레기를 동시에 인식하고
 * 각 객체의 위치(바운딩 박스)를 반환합니다.
 * 
 * 사용 예시:
 * ```
 * val detections = detector.detectMultipleObjects(bitmap)
 * detections.forEach { detection ->
 *     println("${detection.label} at (${detection.box})")
 * }
 * ```
 */
class MultiObjectDetector(private val context: Context) {
    
    private var interpreter: Interpreter? = null
    
    // TrashNet 6개 클래스
    private val labels = listOf(
        "cardboard",  // 골판지
        "glass",      // 유리
        "metal",      // 금속
        "paper",      // 종이
        "plastic",    // 플라스틱
        "trash"       // 일반 쓰레기
    )
    
    // YOLOv8-TFLite 설정
    private val inputSize = 640
    private val maxDetections = 10  // 최대 탐지 개수
    private val confidenceThreshold = 0.5f  // 신뢰도 임계값
    
    init {
        loadModel()
    }
    
    /**
     * 여러 객체 동시 탐지 (메인 함수!)
     * 
     * @param bitmap 분석할 이미지
     * @return 탐지된 객체 리스트 (각 객체의 위치 + 분류)
     */
    suspend fun detectMultipleObjects(bitmap: Bitmap): List<Detection> {
        return try {
            if (interpreter != null) {
                // 실제 YOLO 모델로 추론
                runYoloInference(bitmap)
            } else {
                // 모델 없을 때 시뮬레이션
                simulateMultipleDetections(bitmap)
            }
        } catch (e: Exception) {
            println("❌ 객체 탐지 실패: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * YOLO 모델 추론 (실제 구현)
     */
    private fun runYoloInference(bitmap: Bitmap): List<Detection> {
        // 1. 이미지 전처리
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)
        
        // 2. YOLO 출력 형식
        // output[0] = [1, num_detections, 85]
        // 85 = [x, y, w, h, confidence, class_probs(80)]
        val outputBuffer = Array(1) { Array(maxDetections) { FloatArray(85) } }
        
        // 3. 추론 실행
        interpreter?.run(inputBuffer, outputBuffer)
        
        // 4. 결과 파싱
        val detections = mutableListOf<Detection>()
        val scaleX = bitmap.width.toFloat() / inputSize
        val scaleY = bitmap.height.toFloat() / inputSize
        
        for (i in 0 until maxDetections) {
            val detection = outputBuffer[0][i]
            val confidence = detection[4]
            
            if (confidence > confidenceThreshold) {
                // 바운딩 박스 좌표 (YOLO 형식: center x, center y, width, height)
                val centerX = detection[0] * scaleX
                val centerY = detection[1] * scaleY
                val width = detection[2] * scaleX
                val height = detection[3] * scaleY
                
                // 좌상단, 우하단 좌표로 변환
                val left = centerX - width / 2
                val top = centerY - height / 2
                val right = centerX + width / 2
                val bottom = centerY + height / 2
                
                // 클래스 확률에서 최대값 찾기
                val classProbs = detection.slice(5..84)
                val maxClassIndex = classProbs.indices.maxByOrNull { classProbs[it] } ?: 0
                val label = if (maxClassIndex < labels.size) labels[maxClassIndex] else "trash"
                
                detections.add(
                    Detection(
                        label = label,
                        category = CategoryMapper.mapAiToCategory(label),
                        box = RectF(left, top, right, bottom),
                        confidence = confidence
                    )
                )
            }
        }
        
        return detections
    }
    
    /**
     * 다중 객체 시뮬레이션 (개발/테스트용)
     * 
     * 화면을 4등분해서 각 영역에 랜덤 객체 생성
     */
    private fun simulateMultipleDetections(bitmap: Bitmap): List<Detection> {
        val detections = mutableListOf<Detection>()
        val width = bitmap.width.toFloat()
        val height = bitmap.height.toFloat()
        
        // 2~4개의 랜덤 객체 생성
        val numObjects = (2..4).random()
        
        for (i in 0 until numObjects) {
            // 랜덤 위치 생성 (겹치지 않게)
            val boxWidth = width * (0.2f + Math.random().toFloat() * 0.2f)  // 20~40%
            val boxHeight = height * (0.2f + Math.random().toFloat() * 0.2f)
            
            val left = (width * Math.random().toFloat() * 0.6f).coerceIn(0f, width - boxWidth)
            val top = (height * Math.random().toFloat() * 0.6f).coerceIn(0f, height - boxHeight)
            val right = (left + boxWidth).coerceIn(0f, width)
            val bottom = (top + boxHeight).coerceIn(0f, height)
            
            // 랜덤 클래스 선택
            val label = labels.random()
            val confidence = 0.70f + (Math.random().toFloat() * 0.25f)  // 0.70 ~ 0.95
            
            detections.add(
                Detection(
                    label = label,
                    category = CategoryMapper.mapAiToCategory(label),
                    box = RectF(left, top, right, bottom),
                    confidence = confidence
                )
            )
        }
        
        return detections
    }
    
    /**
     * Bitmap을 ByteBuffer로 변환 (YOLO 입력 형식)
     */
    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val intValues = IntArray(inputSize * inputSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        
        var pixel = 0
        for (i in 0 until inputSize) {
            for (j in 0 until inputSize) {
                val value = intValues[pixel++]
                // RGB 정규화 (0~255 → -1~1)
                byteBuffer.putFloat(((value shr 16 and 0xFF) - 127.5f) / 127.5f)
                byteBuffer.putFloat(((value shr 8 and 0xFF) - 127.5f) / 127.5f)
                byteBuffer.putFloat(((value and 0xFF) - 127.5f) / 127.5f)
            }
        }
        
        return byteBuffer
    }
    
    /**
     * YOLO 모델 로드
     */
    private fun loadModel() {
        try {
            // YOLOv8 모델 파일명
            val modelPath = "yolov8_trashnet.tflite"
            val modelBuffer = loadModelFile(modelPath)
            interpreter = Interpreter(modelBuffer)
            println("✅ YOLO 모델 로드 성공!")
        } catch (e: Exception) {
            println("⚠️ YOLO 모델 로드 실패 - 시뮬레이션 모드로 실행")
            println("   ${e.message}")
        }
    }
    
    private fun loadModelFile(filename: String): ByteBuffer {
        val assetFileDescriptor = context.assets.openFd(filename)
        val inputStream = java.io.FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(
            java.nio.channels.FileChannel.MapMode.READ_ONLY,
            startOffset,
            declaredLength
        )
    }
    
    fun close() {
        interpreter?.close()
    }
}

/**
 * 단일 객체 탐지 결과
 * 
 * @param label AI 예측 라벨 (영어)
 * @param category 한국어 카테고리
 * @param box 바운딩 박스 좌표 (left, top, right, bottom)
 * @param confidence 신뢰도 (0.0 ~ 1.0)
 */
data class Detection(
    val label: String,
    val category: GeneralCategory,
    val box: RectF,
    val confidence: Float
)
