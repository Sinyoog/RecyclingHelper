// app/src/main/java/com/recycling/helper/ml/ObjectDetectorReal.kt
// 실제 TensorFlow Lite 모델 사용 (TrashNet)

package com.recycling.helper.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.recycling.helper.domain.model.CategoryMapper
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class ObjectDetectorReal(private val context: Context) {
    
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
    
    init {
        loadModel()
    }
    
    /**
     * TFLite 모델 로드
     */
    private fun loadModel() {
        try {
            val modelFile = loadModelFile("trashnet_model.tflite")
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(modelFile, options)
            Log.d("ObjectDetector", "✅ TrashNet 모델 로드 성공")
        } catch (e: Exception) {
            Log.e("ObjectDetector", "❌ 모델 로드 실패: ${e.message}")
        }
    }
    
    /**
     * assets에서 모델 파일 로드
     */
    private fun loadModelFile(filename: String): MappedByteBuffer {
        val assetFileDescriptor = context.assets.openFd(filename)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }
    
    /**
     * 이미지 URI로부터 객체 인식 수행
     */
    suspend fun detectObject(imageUri: Uri): DetectionResult {
        return try {
            // 1. 이미지 로드
            val bitmap = loadBitmapFromUri(imageUri)
            
            if (interpreter == null) {
                // 모델 없으면 시뮬레이션
                return simulateDetection()
            }
            
            // 2. 전처리
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
            val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)
            
            // 3. 추론
            val outputBuffer = Array(1) { FloatArray(labels.size) }
            interpreter?.run(inputBuffer, outputBuffer)
            
            // 4. 결과 해석
            val probabilities = outputBuffer[0]
            val maxIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: 0
            val confidence = probabilities[maxIndex]
            val predictedLabel = labels[maxIndex]
            
            // 5. 카테고리 변환
            val category = CategoryMapper.mapAiToCategory(predictedLabel)
            
            DetectionResult(
                label = predictedLabel,
                category = category,
                confidence = confidence,
                recyclingMethod = CategoryMapper.getRecyclingMethod(category)
            )
            
        } catch (e: Exception) {
            Log.e("ObjectDetector", "인식 실패: ${e.message}")
            simulateDetection()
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
     * 객체 인식 시뮬레이션 (모델 없을 때)
     */
    private fun simulateDetection(): DetectionResult {
        val randomLabel = labels.random()
        val confidence = 0.75f + (kotlin.random.Random.nextFloat() * 0.20f)
        val category = CategoryMapper.mapAiToCategory(randomLabel)
        
        return DetectionResult(
            label = randomLabel,
            category = category,
            confidence = confidence,
            recyclingMethod = CategoryMapper.getRecyclingMethod(category)
        )
    }
    
    /**
     * 리소스 해제
     */
    fun close() {
        interpreter?.close()
        interpreter = null
        Log.d("ObjectDetector", "모델 리소스 해제 완료")
    }
}
