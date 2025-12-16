package com.recycling.helper.presentation.statistics

import com.recycling.helper.data.local.entity.DetectionSession
import com.recycling.helper.data.local.entity.RecyclingRecordV2

/**
 * 다중 객체 탐지 통계 조회
 * 
 * 여러 객체가 저장된 통계를 효율적으로 조회하고 표시합니다.
 */

// ========================================
// 📊 통계 데이터 모델
// ========================================

/**
 * 기간별 통계
 */
data class PeriodStatistics(
    val totalSessions: Int,         // 총 촬영 횟수
    val totalDetections: Int,       // 총 탐지 객체 수
    val categoryBreakdown: Map<String, Int>,  // 카테고리별 개수
    val avgDetectionsPerSession: Float,       // 촬영당 평균 객체 수
    val mostDetectedCategory: String?,        // 가장 많이 탐지된 카테고리
    val recyclableCount: Int,                 // 재활용 가능 개수
    val trashCount: Int                       // 일반쓰레기 개수
)

/**
 * 세션별 상세 기록
 */
data class SessionDetail(
    val session: DetectionSession,
    val detections: List<RecyclingRecordV2>
) {
    val categories: List<String>
        get() = detections.map { it.itemName }.distinct()
    
    val totalConfidence: Float
        get() = detections.sumOf { it.confidence.toDouble() }.toFloat()
    
    val avgConfidence: Float
        get() = if (detections.isEmpty()) 0f else totalConfidence / detections.size
}

// ========================================
// 📈 통계 계산 함수
// ========================================

/**
 * 이번 주 통계
 */
fun calculateWeeklyStats(records: List<RecyclingRecordV2>): PeriodStatistics {
    val sessions = records.groupBy { it.sessionId }
    
    return PeriodStatistics(
        totalSessions = sessions.size,
        totalDetections = records.size,
        categoryBreakdown = records.groupBy { it.itemName }
            .mapValues { entry -> entry.value.size },
        avgDetectionsPerSession = if (sessions.isEmpty()) 0f 
            else records.size.toFloat() / sessions.size,
        mostDetectedCategory = records.groupBy { it.itemName }
            .maxByOrNull { entry -> entry.value.size }?.key,
        recyclableCount = records.filter { it.itemName != "일반쓰레기" }.size,
        trashCount = records.filter { it.itemName == "일반쓰레기" }.size
    )
}

/**
 * 이번 달 통계
 */
fun calculateMonthlyStats(records: List<RecyclingRecordV2>): PeriodStatistics {
    return calculateWeeklyStats(records)  // 같은 로직
}

/**
 * 카테고리별 추세 분석
 */
fun calculateCategoryTrend(
    records: List<RecyclingRecordV2>,
    category: String
): CategoryTrend {
    val categoryRecords = records.filter { it.itemName == category }
    val weeklyBreakdown = categoryRecords.groupBy { it.weekOfYear }
        .mapValues { entry -> entry.value.size }
    
    return CategoryTrend(
        category = category,
        totalNumber = categoryRecords.size,
        weeklyBreakdown = weeklyBreakdown,
        avgConfidence = categoryRecords.map { it.confidence }.average().toFloat()
    )
}

data class CategoryTrend(
    val category: String,
    val totalNumber: Int,
    val weeklyBreakdown: Map<Int, Int>,
    val avgConfidence: Float
)

// ========================================
// 📊 통계 출력 예시
// ========================================

fun printStatistics(stats: PeriodStatistics) {
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    println("📊 재활용 통계")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    println()
    println("📷 총 촬영: ${stats.totalSessions}회")
    println("🔍 탐지 객체: ${stats.totalDetections}개")
    println("📈 평균: ${String.format("%.1f", stats.avgDetectionsPerSession)}개/회")
    println()
    println("카테고리별 분포:")
    stats.categoryBreakdown.entries
        .sortedByDescending { it.value }
        .forEach { entry ->
            val percentage = (entry.value.toFloat() / stats.totalDetections * 100).toInt()
            println("  ${entry.key}: ${entry.value}개 ($percentage%)")
        }
    println()
    println("♻️ 재활용: ${stats.recyclableCount}개")
    println("🗑️ 일반쓰레기: ${stats.trashCount}개")
    println()
    val recyclableRate = if (stats.totalDetections > 0) {
        (stats.recyclableCount.toFloat() / stats.totalDetections * 100).toInt()
    } else 0
    println("재활용률: $recyclableRate%")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
}
