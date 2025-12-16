// app/src/main/java/com/recycling/helper/data/local/entity/RecyclingRecord.kt
// 재활용 인식 기록 엔티티

package com.recycling.helper.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 재활용 품목 인식 기록
 * AI가 인식한 쓰레기를 저장하여 통계에 활용
 */
@Entity(tableName = "recycling_records")
data class RecyclingRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 인식된 품목 정보
    val itemName: String,           // 품목명 (예: "투명 페트병")
    val categoryGeneral: String,    // 일반 모드 카테고리 (6단계)
    val categoryExpert: String?,    // 전문가 모드 카테고리 (9단계, 없으면 null)
    
    // AI 인식 정보
    val confidence: Float,          // 신뢰도 (0.0 ~ 1.0)
    val imageUri: String?,          // 사진 경로 (선택)
    
    // 시간 정보
    val timestamp: Long = System.currentTimeMillis(),  // 인식 시간
    val year: Int,                  // 년도
    val month: Int,                 // 월 (1-12)
    val weekOfYear: Int,            // 연중 주차 (1-53)
    val dayOfWeek: Int              // 요일 (1=월요일, 7=일요일)
) {
    companion object {
        /**
         * 현재 시간으로 RecyclingRecord 생성
         */
        fun create(
            itemName: String,
            categoryGeneral: String,
            categoryExpert: String?,
            confidence: Float,
            imageUri: String?
        ): RecyclingRecord {
            val calendar = java.util.Calendar.getInstance()
            return RecyclingRecord(
                itemName = itemName,
                categoryGeneral = categoryGeneral,
                categoryExpert = categoryExpert,
                confidence = confidence,
                imageUri = imageUri,
                year = calendar.get(java.util.Calendar.YEAR),
                month = calendar.get(java.util.Calendar.MONTH) + 1,
                weekOfYear = calendar.get(java.util.Calendar.WEEK_OF_YEAR),
                dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            )
        }
    }
}
