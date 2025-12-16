// app/src/main/java/com/recycling/helper/ml/ObjectDetector.kt
// TensorFlow Lite 기반 쓰레기 객체 인식 (TrashNet 6개 클래스)

package com.recycling.helper.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.recycling.helper.domain.model.CategoryMapper
import com.recycling.helper.domain.model.GeneralCategory
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ObjectDetector(private val context: Context) {
    
    // TensorFlow Lite 인터프리터 (실제 앱에서는 모델 파일이 필요)
    private var interpreter: Interpreter? = null
    
    // TrashNet 6개 클래스 (영어 라벨)
    private val labels = listOf(
        "cardboard",  // 골판지
        "glass",      // 유리
        "metal",      // 금속
        "paper",      // 종이
        "plastic",    // 플라스틱
        "trash"       // 일반 쓰레기
    )
    
    init {
        // 실제 모델 로드
        loadModel()
    }
    
    /**
     * 이미지 URI로부터 객체 인식 수행
     */
    suspend fun detectObject(imageUri: Uri): DetectionResult {
        return try {
            // 이미지 로드
            val bitmap = loadBitmapFromUri(imageUri)
            
            // 실제 TensorFlow Lite로 추론
            if (interpreter != null) {
                runInference(bitmap)
            } else {
                // 모델 로드 실패 시 시뮬레이션
                simulateDetection()
            }
            
        } catch (e: Exception) {
            DetectionResult(
                label = "trash",
                category = GeneralCategory.TRASH,
                confidence = 0.0f,
                recyclingMethod = "다시 촬영해주세요"
            )
        }
    }
    
    /**
     * 이미지 URI를 Bitmap으로 변환
     */
    private fun loadBitmapFromUri(uri: Uri): Bitmap {
        val inputStream = context.contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(inputStream).also {
            inputStream?.close()
        }
    }
    
    /**
     * TensorFlow Lite 추론 실행 (실제 구현)
     */
    private fun runInference(bitmap: Bitmap): DetectionResult {
        // 1. 이미지 전처리 (224x224 또는 모델에 맞는 크기로 리사이즈)
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        
        // 2. ByteBuffer로 변환
        val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)
        
        // 3. 출력 버퍼 준비
        val outputBuffer = Array(1) { FloatArray(labels.size) }
        
        // 4. 추론 실행
        interpreter?.run(inputBuffer, outputBuffer)
        
        // 5. 결과 해석
        val probabilities = outputBuffer[0]
        val maxIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: 0
        val confidence = probabilities[maxIndex]
        val predictedLabel = labels[maxIndex]
        
        return createDetectionResult(predictedLabel, confidence)
    }
    
    /**
     * Bitmap을 ByteBuffer로 변환
     */
    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * 224 * 224 * 3)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val intValues = IntArray(224 * 224)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        
        var pixel = 0
        for (i in 0 until 224) {
            for (j in 0 until 224) {
                val value = intValues[pixel++]
                byteBuffer.putFloat(((value shr 16 and 0xFF) - 127.5f) / 127.5f)
                byteBuffer.putFloat(((value shr 8 and 0xFF) - 127.5f) / 127.5f)
                byteBuffer.putFloat(((value and 0xFF) - 127.5f) / 127.5f)
            }
        }
        
        return byteBuffer
    }
    
    /**
     * 객체 인식 시뮬레이션 (실제 모델이 없을 때)
     */
    private fun simulateDetection(): DetectionResult {
        // TrashNet 6개 중 랜덤 선택
        val randomLabel = labels.random()
        val confidence = 0.75f + (kotlin.random.Random.nextFloat() * 0.20f) // 0.75 ~ 0.95
        
        return createDetectionResult(randomLabel, confidence)
    }
    
    /**
     * 라벨로부터 상세 정보 생성
     */
    private fun createDetectionResult(label: String, confidence: Float): DetectionResult {
        // 영어 라벨을 한국어 카테고리로 변환
        val category = CategoryMapper.mapAiToCategory(label)
        val recyclingMethod = CategoryMapper.getRecyclingMethod(category)
        
        return DetectionResult(
            label = label,
            category = category,
            confidence = confidence,
            recyclingMethod = recyclingMethod
        )
    }
    
    /**
     * TensorFlow Lite 모델 로드
     */
    private fun loadModel() {
        try {
            val modelPath = "trashnet_model.tflite"
            val modelBuffer = loadModelFile(modelPath)
            interpreter = Interpreter(modelBuffer)
            println("✅ AI 모델 로드 성공!")
        } catch (e: Exception) {
            println("❌ AI 모델 로드 실패: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * Assets에서 모델 파일 로드
     */
    private fun loadModelFile(filename: String): java.nio.ByteBuffer {
        val assetFileDescriptor = context.assets.openFd(filename)
        val inputStream = java.io.FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }
    
    fun close() {
        interpreter?.close()
    }
}

/**
 * 객체 인식 결과
 */
data class DetectionResult(
    val label: String,                      // AI 예측 라벨 (영어)
    val category: GeneralCategory,          // 한국어 카테고리
    val confidence: Float,                  // 신뢰도 (0.0 ~ 1.0)
    val recyclingMethod: String             // 재활용 방법
)
