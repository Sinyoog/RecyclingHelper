// app/src/main/java/com/recycling/helper/domain/model/RecyclingCategoryModel.kt
// 쓰레기 분류 카테고리 (일반 6단계 / 전문가 9단계)

package com.recycling.helper.domain.model

/**
 * 일반 모드 카테고리 (TrashNet 6단계)
 */
enum class GeneralCategory(
    val koreanName: String,
    val englishName: String,
    val description: String,
    val color: String
) {
    CARDBOARD(
        "골판지",
        "Cardboard",
        "골판지 박스, 포장재",
        "#8D6E63"  // Brown
    ),
    GLASS(
        "유리",
        "Glass",
        "유리병, 유리 제품",
        "#00BCD4"  // Cyan
    ),
    METAL(
        "금속",
        "Metal",
        "캔, 금속 제품",
        "#FF9800"  // Orange
    ),
    PAPER(
        "종이",
        "Paper",
        "종이, 신문지",
        "#8BC34A"  // Green
    ),
    PLASTIC(
        "플라스틱",
        "Plastic",
        "플라스틱 용기, 병",
        "#2196F3"  // Blue
    ),
    TRASH(
        "일반 쓰레기",
        "Trash",
        "재활용 불가 쓰레기",
        "#757575"  // Gray
    );
    
    companion object {
        fun fromKorean(name: String): GeneralCategory? {
            return values().find { it.koreanName == name }
        }
        
        fun fromEnglish(name: String): GeneralCategory? {
            return values().find { it.englishName.equals(name, ignoreCase = true) }
        }
    }
}

/**
 * 전문가 모드 카테고리 (나중에 구현)
 * 현재는 일반 모드(TrashNet 6개)만 지원
 */
enum class ExpertCategory(
    val code: String,
    val koreanName: String,
    val englishName: String,
    val description: String,
    val importance: String,
    val color: String
) {
    // 나중에 추가 예정
    COMING_SOON(
        "0",
        "준비중",
        "Coming Soon",
        "전문가 모드 준비중",
        "추후 업데이트",
        "#757575"
    );
    
    companion object {
        fun fromCode(code: String): ExpertCategory? {
            return values().find { it.code == code }
        }
        
        fun fromKorean(name: String): ExpertCategory? {
            return values().find { it.koreanName == name }
        }
    }
}

/**
 * 품목별 카테고리 매핑 (TrashNet 6개 클래스)
 */
object CategoryMapper {
    
    /**
     * TrashNet 영어 라벨 → 한국어 카테고리 맵핑
     */
    private val trashnetToKorean = mapOf(
        "cardboard" to GeneralCategory.CARDBOARD,
        "glass" to GeneralCategory.GLASS,
        "metal" to GeneralCategory.METAL,
        "paper" to GeneralCategory.PAPER,
        "plastic" to GeneralCategory.PLASTIC,
        "trash" to GeneralCategory.TRASH
    )
    
    /**
     * AI 예측 결과(영어) → 한국어 카테고리
     */
    fun mapAiToCategory(aiPrediction: String): GeneralCategory {
        val normalized = aiPrediction.lowercase().trim()
        return trashnetToKorean[normalized] ?: GeneralCategory.TRASH
    }
    
    /**
     * 카테고리 → 배출 방법
     */
    fun getRecyclingMethod(category: GeneralCategory): String {
        return when (category) {
            GeneralCategory.CARDBOARD -> 
                "골판지는 펼쳐서 끈으로 묶어 배출하세요. 테이프와 스티커는 제거해주세요."
            
            GeneralCategory.GLASS -> 
                "유리병은 내용물을 비우고 뚜껑을 분리한 후 배출하세요. 깨진 유리는 신문지에 싸서 일반 쓰레기로 버려주세요."
            
            GeneralCategory.METAL -> 
                "캔은 내용물을 비우고 압착하여 배출하세요. 부탄가스 캔은 구멍을 뚫어주세요."
            
            GeneralCategory.PAPER -> 
                "종이는 물기가 없도록 말려서 배출하세요. 코팅된 종이는 일반 쓰레기입니다."
            
            GeneralCategory.PLASTIC -> 
                "플라스틱은 내용물을 비우고 깨끗이 헹궈서 배출하세요. 라벨을 제거하면 더 좋습니다."
            
            GeneralCategory.TRASH -> 
                "재활용이 불가능한 쓰레기입니다. 종량제 봉투에 배출하세요."
        }
    }
    
    /**
     * 카테고리 → 배출 장소
     */
    fun getDisposalLocation(category: GeneralCategory): String {
        return when (category) {
            GeneralCategory.CARDBOARD -> "종이류 수거함"
            GeneralCategory.GLASS -> "유리병 수거함"
            GeneralCategory.METAL -> "캔/고철 수거함"
            GeneralCategory.PAPER -> "종이류 수거함"
            GeneralCategory.PLASTIC -> "플라스틱 수거함"
            GeneralCategory.TRASH -> "종량제 봉투"
        }
    }
    
    /**
     * Fallback: 품목명으로 카테고리 추측
     */
    fun getGeneralCategory(itemName: String): GeneralCategory {
        return when {
            itemName.contains("골판지") || itemName.contains("박스") -> GeneralCategory.CARDBOARD
            itemName.contains("유리") || itemName.contains("병") -> GeneralCategory.GLASS
            itemName.contains("캔") || itemName.contains("금속") -> GeneralCategory.METAL
            itemName.contains("종이") -> GeneralCategory.PAPER
            itemName.contains("플라스틱") -> GeneralCategory.PLASTIC
            else -> GeneralCategory.TRASH
        }
    }
}
