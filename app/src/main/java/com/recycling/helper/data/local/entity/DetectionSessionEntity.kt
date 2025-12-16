package com.recycling.helper.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 다중 객체 탐지 세션
 * 
 * 한 번의 촬영으로 여러 객체가 탐지되었을 때
 * 세션 ID로 묶어서 관리합니다.
 * 
 * 예시:
 * 사진 1장 촬영 → sessionId: "20251215_143022_abc"
 *   - 플라스틱 (sessionId 동일)
 *   - 종이 (sessionId 동일)
 *   - 유리 (sessionId 동일)
 */
@Entity(tableName = "detection_sessions")
data class DetectionSession(
    @PrimaryKey
    val sessionId: String,              // 세션 고유 ID
    val timestamp: Long,                // 촬영 시간
    val imageUri: String?,              // 촬영한 사진 경로
    val totalDetections: Int,           // 탐지된 객체 수
    val year: Int,
    val month: Int,
    val weekOfYear: Int,
    val dayOfWeek: Int
) {
    companion object {
        /**
         * 새 세션 생성
         */
        fun create(imageUri: String?, totalDetections: Int): DetectionSession {
            val timestamp = System.currentTimeMillis()
            val sessionId = "session_${timestamp}_${(1000..9999).random()}"
            val calendar = java.util.Calendar.getInstance()
            
            return DetectionSession(
                sessionId = sessionId,
                timestamp = timestamp,
                imageUri = imageUri,
                totalDetections = totalDetections,
                year = calendar.get(java.util.Calendar.YEAR),
                month = calendar.get(java.util.Calendar.MONTH) + 1,
                weekOfYear = calendar.get(java.util.Calendar.WEEK_OF_YEAR),
                dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            )
        }
    }
}

/**
 * 개선된 RecyclingRecord - 다중 객체 지원
 * 
 * sessionId를 통해 같은 사진에서 탐지된 객체들을 그룹화
 */
@Entity(tableName = "recycling_records_v2")
data class RecyclingRecordV2(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 세션 정보 (같은 촬영)
    val sessionId: String,              // 어떤 촬영에서 나온 결과인지
    
    // 인식된 품목 정보
    val itemName: String,               // 품목명 (예: "플라스틱")
    val categoryGeneral: String,        // 일반 카테고리
    val categoryExpert: String?,        // 전문가 카테고리
    
    // AI 인식 정보
    val confidence: Float,              // 신뢰도
    val boundingBox: String?,           // 바운딩 박스 좌표 (JSON)
    
    // 시간 정보
    val timestamp: Long,
    val year: Int,
    val month: Int,
    val weekOfYear: Int,
    val dayOfWeek: Int
) {
    companion object {
        /**
         * Detection 객체로부터 RecyclingRecord 생성
         */
        fun fromDetection(
            sessionId: String,
            detection: com.recycling.helper.ml.Detection,
            timestamp: Long
        ): RecyclingRecordV2 {
            val calendar = java.util.Calendar.getInstance()
            calendar.timeInMillis = timestamp
            
            return RecyclingRecordV2(
                sessionId = sessionId,
                itemName = getCategoryKorean(detection.label),
                categoryGeneral = detection.category.name,
                categoryExpert = null,
                confidence = detection.confidence,
                boundingBox = "${detection.box.left},${detection.box.top},${detection.box.right},${detection.box.bottom}",
                timestamp = timestamp,
                year = calendar.get(java.util.Calendar.YEAR),
                month = calendar.get(java.util.Calendar.MONTH) + 1,
                weekOfYear = calendar.get(java.util.Calendar.WEEK_OF_YEAR),
                dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            )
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
}
