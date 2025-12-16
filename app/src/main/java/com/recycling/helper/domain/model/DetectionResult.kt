// app/src/main/java/com/recycling/helper/domain/model/DetectionResult.kt
// AI 분석 결과 도메인 모델

package com.recycling.helper.domain.model

/**
 * AI 분석 결과
 * 
 * @property detectedItems 감지된 품목 리스트
 * @property imageUri 분석한 이미지 URI
 * @property timestamp 분석 시각
 * @property mode 분류 모드 (일반/전문가)
 */
data class DetectionResult(
    val detectedItems: List<DetectedItem>,
    val imageUri: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mode: ClassificationMode = ClassificationMode.GENERAL
)

/**
 * 감지된 품목
 * 
 * @property item 재활용 품목
 * @property confidence 정확도 (0-100)
 * @property boundingBox 바운딩 박스 좌표 (선택)
 * @property alternatives 대안 후보 리스트
 */
data class DetectedItem(
    val item: RecyclingItem,
    val confidence: Int,
    val boundingBox: BoundingBox? = null,
    val alternatives: List<AlternativeItem> = emptyList()
)

/**
 * 바운딩 박스
 * 
 * @property left 왼쪽 x 좌표
 * @property top 위쪽 y 좌표
 * @property right 오른쪽 x 좌표
 * @property bottom 아래쪽 y 좌표
 */
data class BoundingBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/**
 * 대안 후보 품목
 * 
 * @property item 재활용 품목
 * @property confidence 정확도
 */
data class AlternativeItem(
    val item: RecyclingItem,
    val confidence: Int
)

/**
 * 분류 모드
 */
enum class ClassificationMode {
    GENERAL,    // 일반 모드
    EXPERT      // 전문가 모드
}
