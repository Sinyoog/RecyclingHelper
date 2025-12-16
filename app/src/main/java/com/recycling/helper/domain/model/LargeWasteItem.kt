// app/src/main/java/com/recycling/helper/domain/model/LargeWasteItem.kt
// 대형폐기물 품목 모델

package com.recycling.helper.domain.model

/**
 * 대형폐기물 품목 데이터 모델
 */
data class LargeWasteItem(
    val region: String,        // 지역 (예: "서울_종로구")
    val category: String,      // 대분류 (예: "가구류", "가전제품")
    val itemName: String,      // 품목명 (예: "침대", "냉장고")
    val specification: String, // 규격 (예: "2인용", "500L 이상")
    val fee: Int              // 수수료(원)
)

/**
 * 지역 정보
 */
data class RegionInfo(
    val code: String,      // 지역 코드 (예: "서울_종로구")
    val displayName: String // 표시 이름 (예: "서울특별시 종로구")
)

/**
 * 지원되는 지역 목록
 */
object SupportedRegions {
    val regions = listOf(
        RegionInfo("서울_종로구", "서울특별시 종로구"),
        RegionInfo("서울_강남구", "서울특별시 강남구"),
        RegionInfo("서울_양천구", "서울특별시 양천구"),
        RegionInfo("서울_중랑구", "서울특별시 중랑구"),
        RegionInfo("서울_구로구", "서울특별시 구로구"),
        RegionInfo("서울_관악구", "서울특별시 관악구"),
        RegionInfo("서울_강북구", "서울특별시 강북구"),
        RegionInfo("서울_송파구", "서울특별시 송파구"),
        RegionInfo("경기_광명시", "경기도 광명시"),
        RegionInfo("부산_해운대구", "부산광역시 해운대구")
    )
    
    /**
     * 지역 코드로 표시 이름 가져오기
     */
    fun getDisplayName(code: String): String {
        return regions.find { it.code == code }?.displayName ?: code
    }
    
    /**
     * 표시 이름으로 지역 코드 가져오기
     */
    fun getCode(displayName: String): String {
        return regions.find { it.displayName == displayName }?.code ?: ""
    }
}
