// app/src/main/java/com/recycling/helper/data/local/ml/TensorFlowLiteHelper.kt
// TensorFlow Lite 모델 로더 헬퍼

package com.recycling.helper.data.local.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.ByteBuffer

/**
 * TensorFlow Lite 모델 로더 및 실행 헬퍼
 * 
 * assets 폴더에서 모델을 로드하고 이미지 분류를 수행합니다.
 */
class TensorFlowLiteHelper(private val context: Context) {
    
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    
    companion object {
        private const val MODEL_FILE = "pest_model.tflite"
        private const val LABELS_FILE = "labels.txt"
        private const val INPUT_SIZE = 224 // 모델 입력 크기
    }
    
    init {
        loadModel()
        loadLabels()
    }
    
    /**
     * assets 폴더에서 TFLite 모델 로드
     */
    private fun loadModel() {
        try {
            val model = FileUtil.loadMappedFile(context, MODEL_FILE)
            val options = Interpreter.Options().apply {
                setNumThreads(4) // 멀티스레드 사용
            }
            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * assets 폴더에서 라벨 파일 로드
     */
    private fun loadLabels() {
        try {
            val reader = BufferedReader(
                InputStreamReader(context.assets.open(LABELS_FILE))
            )
            labels = reader.readLines()
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 이미지 분류 실행
     * 
     * @param bitmap 입력 이미지
     * @return 분류 결과 (라벨: 신뢰도)
     */
    fun classify(bitmap: Bitmap): List<ClassificationResult> {
        val interpreter = this.interpreter ?: return emptyList()
        
        // 이미지 전처리
        val tensorImage = preprocessImage(bitmap)
        
        // 출력 버퍼 준비
        val outputArray = Array(1) { FloatArray(labels.size) }
        
        // 모델 실행
        interpreter.run(tensorImage.buffer, outputArray)
        
        // 결과 파싱
        return parseResults(outputArray[0])
    }
    
    /**
     * 이미지 전처리
     * 
     * - 크기 조정 (224x224)
     * - 정규화
     */
    private fun preprocessImage(bitmap: Bitmap): TensorImage {
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(INPUT_SIZE, INPUT_SIZE, ResizeOp.ResizeMethod.BILINEAR))
            .build()
        
        val tensorImage = TensorImage.fromBitmap(bitmap)
        return imageProcessor.process(tensorImage)
    }
    
    /**
     * 분류 결과 파싱
     * 
     * @param output 모델 출력 배열
     * @return 정렬된 분류 결과 리스트 (신뢰도 높은 순)
     */
    private fun parseResults(output: FloatArray): List<ClassificationResult> {
        return output.mapIndexed { index, confidence ->
            ClassificationResult(
                label = labels.getOrNull(index) ?: "Unknown",
                confidence = (confidence * 100).toInt().coerceIn(0, 100)
            )
        }
        .sortedByDescending { it.confidence }
        .take(5) // 상위 5개만 반환
    }
    
    /**
     * 리소스 해제
     */
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}

/**
 * 분류 결과 데이터 클래스
 * 
 * @property label 라벨명
 * @property confidence 신뢰도 (0-100)
 */
data class ClassificationResult(
    val label: String,
    val confidence: Int
)
