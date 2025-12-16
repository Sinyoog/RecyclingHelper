// app/src/main/java/com/recycling/helper/domain/model/RecyclingItem.kt
// 재활용 품목 도메인 모델

package com.recycling.helper.domain.model

/**
 * 재활용 품목
 * 
 * @property id 고유 ID
 * @property name 품목명 (예: "PET병", "비닐봉지")
 * @property category 재활용 카테고리
 * @property subCategory 세부 카테고리 (전문가 모드용)
 * @property disposalMethod 배출 방법
 * @property imageUrl 품목 이미지 URL (선택)
 */
data class RecyclingItem(
    val id: String,
    val name: String,
    val category: RecyclingCategory,
    val subCategory: String? = null,
    val disposalMethod: DisposalMethod,
    val imageUrl: String? = null
)

/**
 * 배출 방법
 * 
 * @property steps 배출 단계 목록
 * @property warning 주의사항 (선택)
 * @property tip 팁 (선택)
 */
data class DisposalMethod(
    val steps: List<String>,
    val warning: String? = null,
    val tip: String? = null
)
