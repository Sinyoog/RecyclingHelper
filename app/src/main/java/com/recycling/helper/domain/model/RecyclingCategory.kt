// app/src/main/java/com/recycling/helper/domain/model/RecyclingCategory.kt
// 재활용 카테고리 정의

package com.recycling.helper.domain.model

/**
 * 재활용 카테고리
 * 
 * 일반 모드에서 표시되는 큰 분류
 */
enum class RecyclingCategory(
    val displayName: String,
    val color: String
) {
    PLASTIC(
        displayName = "플라스틱",
        color = "#4FC3F7"
    ),
    PAPER(
        displayName = "종이",
        color = "#A1887F"
    ),
    GLASS(
        displayName = "유리",
        color = "#9575CD"
    ),
    METAL(
        displayName = "금속",
        color = "#757575"
    ),
    VINYL(
        displayName = "비닐",
        color = "#FFB74D"
    ),
    CAN(
        displayName = "캔",
        color = "#90A4AE"
    ),
    FOOD_WASTE(
        displayName = "음식물",
        color = "#81C784"
    ),
    GENERAL_WASTE(
        displayName = "일반쓰레기",
        color = "#BDBDBD"
    ),
    UNKNOWN(
        displayName = "알 수 없음",
        color = "#9E9E9E"
    );

    companion object {
        fun fromString(value: String): RecyclingCategory {
            return entries.find { 
                it.displayName.equals(value, ignoreCase = true) 
            } ?: UNKNOWN
        }
    }
}
