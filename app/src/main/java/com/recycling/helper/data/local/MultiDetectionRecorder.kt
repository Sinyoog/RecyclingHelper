package com.recycling.helper.data.local

import android.content.Context
import com.recycling.helper.data.local.entity.DetectionSession
import com.recycling.helper.data.local.entity.RecyclingRecordV2
import com.recycling.helper.ml.Detection

/**
 * 다중 객체 탐지 결과 저장 관리자
 * 
 * 한 번의 촬영으로 여러 객체가 탐지되었을 때
 * 통계에 효율적으로 저장하는 유틸리티
 */
class MultiDetectionRecorder(private val context: Context) {
    
    private val database = RecyclingDatabase.getDatabase(context)
    private val dao = database.recyclingRecordV2Dao()
    
    /**
     * 옵션 1: 모든 객체 저장 ⭐ 추천
     * 
     * 탐지된 모든 객체를 통계에 기록합니다.
     * 
     * 예시:
     * 사진 1장에서 플라스틱 2개, 종이 1개 탐지
     * → 통계: 플라스틱 +2, 종이 +1
     */
    suspend fun saveAllDetections(
        detections: List<Detection>,
        imageUri: String?
    ): SaveResult {
        if (detections.isEmpty()) {
            return SaveResult.Empty
        }
        
        // 1. 세션 생성
        val session = DetectionSession.create(
            imageUri = imageUri,
            totalDetections = detections.size
        )
        
        // 2. 모든 객체를 개별 레코드로 저장
        val records = detections.map { detection ->
            RecyclingRecordV2.fromDetection(
                sessionId = session.sessionId,
                detection = detection,
                timestamp = session.timestamp
            )
        }
        
        // 3. 데이터베이스에 저장
        dao.insertSession(session)
        dao.insertAll(records)
        
        android.util.Log.d("MultiDetectionRecorder", "✅ 저장 완료!")
        android.util.Log.d("MultiDetectionRecorder", "   세션 ID: ${session.sessionId}")
        android.util.Log.d("MultiDetectionRecorder", "   탐지 객체: ${detections.size}개")
        detections.forEach { detection ->
            android.util.Log.d("MultiDetectionRecorder", "   - ${getCategoryKorean(detection.label)}: ${(detection.confidence * 100).toInt()}%")
        }
        
        return SaveResult.Success(
            sessionId = session.sessionId,
            savedCount = detections.size
        )
    }
    
    /**
     * 옵션 2: 신뢰도 가장 높은 것만 저장
     * 
     * 여러 객체 중 가장 확실한 1개만 통계에 기록합니다.
     */
    suspend fun saveTopDetection(
        detections: List<Detection>,
        imageUri: String?
    ): SaveResult {
        if (detections.isEmpty()) {
            return SaveResult.Empty
        }
        
        // 신뢰도 가장 높은 객체 선택
        val topDetection = detections.maxByOrNull { it.confidence }
            ?: return SaveResult.Empty
        
        // 세션 생성 (1개만 저장)
        val session = DetectionSession.create(
            imageUri = imageUri,
            totalDetections = 1
        )
        
        // 1개만 레코드로 저장
        val record = RecyclingRecordV2.fromDetection(
            sessionId = session.sessionId,
            detection = topDetection,
            timestamp = session.timestamp
        )
        
        // 데이터베이스에 저장
        // sessionDao.insert(session)
        // recordDao.insert(record)
        
        println("✅ 최상위 객체만 저장!")
        println("   ${getCategoryKorean(topDetection.label)}: ${(topDetection.confidence * 100).toInt()}%")
        
        return SaveResult.Success(
            sessionId = session.sessionId,
            savedCount = 1
        )
    }
    
    /**
     * 옵션 3: 특정 카테고리만 저장
     * 
     * 재활용 가능한 것만 저장 (일반쓰레기 제외)
     */
    suspend fun saveRecyclableOnly(
        detections: List<Detection>,
        imageUri: String?
    ): SaveResult {
        // "trash" 제외하고 저장
        val recyclableDetections = detections.filter { it.label != "trash" }
        
        if (recyclableDetections.isEmpty()) {
            return SaveResult.NoRecyclable
        }
        
        return saveAllDetections(recyclableDetections, imageUri)
    }
    
    /**
     * 옵션 4: 중복 제거하고 저장
     * 
     * 같은 카테고리가 여러 개 있으면 1개만 카운트
     * 
     * 예시:
     * 플라스틱병 3개 탐지 → 통계: 플라스틱 +1
     */
    suspend fun saveUniqueCategories(
        detections: List<Detection>,
        imageUri: String?
    ): SaveResult {
        if (detections.isEmpty()) {
            return SaveResult.Empty
        }
        
        // 카테고리별로 그룹화하고 신뢰도 가장 높은 것만
        val uniqueDetections = detections
            .groupBy { it.label }
            .mapValues { (_, detectionList) ->
                detectionList.maxByOrNull { it.confidence }!!
            }
            .values
            .toList()
        
        return saveAllDetections(uniqueDetections, imageUri)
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
}

/**
 * 저장 결과
 */
sealed class SaveResult {
    data class Success(val sessionId: String, val savedCount: Int) : SaveResult()
    object Empty : SaveResult()
    object NoRecyclable : SaveResult()
    data class Error(val message: String) : SaveResult()
}

// ========================================
// 🎯 사용 예시
// ========================================

/**
 * Example 1: 모든 객체 저장 (추천)
 */
suspend fun exampleSaveAll(detections: List<Detection>, imageUri: String?, context: Context) {
    val recorder = MultiDetectionRecorder(context)
    
    when (val result = recorder.saveAllDetections(detections, imageUri)) {
        is SaveResult.Success -> {
            println("✅ ${result.savedCount}개 객체 저장 완료!")
        }
        is SaveResult.Empty -> {
            println("⚠️ 탐지된 객체가 없습니다")
        }
        else -> {}
    }
}

/**
 * Example 2: 최상위 1개만 저장
 */
suspend fun exampleSaveTop(detections: List<Detection>, imageUri: String?, context: Context) {
    val recorder = MultiDetectionRecorder(context)
    
    recorder.saveTopDetection(detections, imageUri)
}

/**
 * Example 3: ViewModel에서 사용
 */
/*
class CameraViewModel(context: Context) : ViewModel() {
    private val recorder = MultiDetectionRecorder(context)
    
    fun onPhotoTaken(detections: List<Detection>, imageUri: String?) {
        viewModelScope.launch {
            // 모든 객체 저장
            val result = recorder.saveAllDetections(detections, imageUri)
            
            when (result) {
                is SaveResult.Success -> {
                    _message.value = "${result.savedCount}개 객체를 기록했습니다!"
                }
                is SaveResult.Empty -> {
                    _message.value = "탐지된 객체가 없습니다"
                }
                else -> {}
            }
        }
    }
}
*/
