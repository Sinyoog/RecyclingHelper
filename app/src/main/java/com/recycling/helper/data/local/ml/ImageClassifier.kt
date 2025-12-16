// app/src/main/java/com/recycling/helper/data/local/ml/ImageClassifier.kt
// 이미지 분류기

package com.recycling.helper.data.local.ml

import android.content.Context
import android.graphics.Bitmap
import com.recycling.helper.domain.model.*

/**
 * 이미지 분류기
 * 
 * TensorFlow Lite 모델을 사용하여 이미지에서 재활용 품목을 감지합니다.
 */
class ImageClassifier(context: Context) {
    
    private val tfLiteHelper = TensorFlowLiteHelper(context)
    
    /**
     * 이미지 분류
     * 
     * @param bitmap 입력 이미지
     * @param mode 분류 모드 (일반/전문가)
     * @return 감지 결과
     */
    fun classify(
        bitmap: Bitmap,
        mode: ClassificationMode = ClassificationMode.GENERAL
    ): List<DetectedItem> {
        // TFLite 모델로 분류
        val results = tfLiteHelper.classify(bitmap)
        
        // 결과를 DetectedItem으로 변환
        return results
            .filter { it.confidence >= 30 } // 30% 이상만 사용
            .map { result ->
                val category = mapLabelToCategory(result.label)
                val item = createRecyclingItem(result.label, category, mode)
                
                DetectedItem(
                    item = item,
                    confidence = result.confidence,
                    boundingBox = null, // 바운딩 박스는 나중에 구현
                    alternatives = emptyList()
                )
            }
    }
    
    /**
     * 라벨을 재활용 카테고리로 매핑
     * 
     * TODO: 실제 라벨에 맞게 매핑 로직 수정 필요
     */
    private fun mapLabelToCategory(label: String): RecyclingCategory {
        return when {
            label.contains("병") || label.contains("페트") -> RecyclingCategory.PLASTIC
            label.contains("종이") || label.contains("박스") -> RecyclingCategory.PAPER
            label.contains("유리") -> RecyclingCategory.GLASS
            label.contains("캔") || label.contains("금속") -> RecyclingCategory.METAL
            label.contains("비닐") -> RecyclingCategory.VINYL
            label.contains("음식") -> RecyclingCategory.FOOD_WASTE
            else -> RecyclingCategory.UNKNOWN
        }
    }
    
    /**
     * RecyclingItem 생성
     */
    private fun createRecyclingItem(
        label: String,
        category: RecyclingCategory,
        mode: ClassificationMode
    ): RecyclingItem {
        val disposalMethod = getDisposalMethod(category)
        
        return RecyclingItem(
            id = label.hashCode().toString(),
            name = label,
            category = category,
            subCategory = if (mode == ClassificationMode.EXPERT) label else null,
            disposalMethod = disposalMethod
        )
    }
    
    /**
     * 카테고리별 배출 방법 반환
     */
    private fun getDisposalMethod(category: RecyclingCategory): DisposalMethod {
        return when (category) {
            RecyclingCategory.PLASTIC -> DisposalMethod(
                steps = listOf(
                    "1) 내용물을 비우세요",
                    "2) 라벨을 제거하세요",
                    "3) 깨끗이 씻어주세요",
                    "4) 압축해서 배출하세요"
                ),
                warning = "비닐 라벨은 일반쓰레기로 분리하세요"
            )
            RecyclingCategory.PAPER -> DisposalMethod(
                steps = listOf(
                    "1) 이물질을 제거하세요",
                    "2) 깨끗하게 펼쳐주세요",
                    "3) 종이류로 배출하세요"
                )
            )
            RecyclingCategory.GLASS -> DisposalMethod(
                steps = listOf(
                    "1) 내용물을 비우세요",
                    "2) 라벨을 제거하세요",
                    "3) 유리병 수거함에 배출하세요"
                )
            )
            RecyclingCategory.METAL -> DisposalMethod(
                steps = listOf(
                    "1) 내용물을 비우세요",
                    "2) 깨끗이 씻어주세요",
                    "3) 캔류로 배출하세요"
                )
            )
            RecyclingCategory.VINYL -> DisposalMethod(
                steps = listOf(
                    "1) 이물질을 제거하세요",
                    "2) 깨끗한 비닐만 모아주세요",
                    "3) 비닐류로 배출하세요"
                ),
                tip = "음식물이 묻은 비닐은 일반쓰레기입니다"
            )
            RecyclingCategory.FOOD_WASTE -> DisposalMethod(
                steps = listOf(
                    "1) 물기를 제거하세요",
                    "2) 음식물쓰레기로 배출하세요"
                ),
                warning = "딱딱한 뼈, 조개껍질 등은 일반쓰레기입니다"
            )
            RecyclingCategory.GENERAL_WASTE -> DisposalMethod(
                steps = listOf(
                    "일반쓰레기로 배출하세요"
                )
            )
            else -> DisposalMethod(
                steps = listOf(
                    "분류가 어려운 경우 주민센터에 문의하세요"
                )
            )
        }
    }
    
    /**
     * 리소스 해제
     */
    fun close() {
        tfLiteHelper.close()
    }
}
