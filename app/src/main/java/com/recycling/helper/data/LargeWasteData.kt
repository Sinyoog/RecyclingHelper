package com.recycling.helper.data

import com.recycling.helper.domain.model.LargeWasteItem
import com.recycling.helper.data.regions.seoul.SeoulJongnoData
import com.recycling.helper.data.regions.seoul.SeoulGangnamData
import com.recycling.helper.data.regions.seoul.SeoulYangcheonData
import com.recycling.helper.data.regions.seoul.SeoulJungnangData
import com.recycling.helper.data.regions.seoul.SeoulGuroData
import com.recycling.helper.data.regions.seoul.SeoulGwanakData
import com.recycling.helper.data.regions.seoul.SeoulGangbukData
import com.recycling.helper.data.regions.seoul.SeoulSongpaData
import com.recycling.helper.data.regions.busan.BusanHaeundaeData
import com.recycling.helper.data.regions.gyeonggi.GyeonggiGwangmyeongData

/**
 * 대형폐기물 수수료 데이터 통합 저장소
 * 
 * 전국 10개 지역 데이터 제공
 * 
 * 서울 (8개):
 * - 종로구 (159개)
 * - 강남구 (131개)
 * - 양천구 (241개)
 * - 중랑구 (178개)
 * - 구로구 (126개)
 * - 관악구 (173개)
 * - 강북구 (142개)
 * - 송파구 (125개)
 * 
 * 부산 (1개):
 * - 해운대구 (187개)
 * 
 * 경기 (1개):
 * - 광명시 (150개)
 * 
 * 총 1,612개 품목
 */
object LargeWasteData {
    
    /**
     * 전체 대형폐기물 품목 데이터 통합
     */
    val allItems: List<LargeWasteItem> by lazy {
        buildList {
            // 서울 지역 (8개구)
            addAll(SeoulJongnoData.items)
            addAll(SeoulGangnamData.items)
            addAll(SeoulYangcheonData.items)
            addAll(SeoulJungnangData.items)
            addAll(SeoulGuroData.items)
            addAll(SeoulGwanakData.items)
            addAll(SeoulGangbukData.items)
            addAll(SeoulSongpaData.items)
            
            // 부산 지역 (1개구)
            addAll(BusanHaeundaeData.items)
            
            // 경기 지역 (1개시)
            addAll(GyeonggiGwangmyeongData.items)
        }
    }
    
    /**
     * 특정 지역의 카테고리 목록 조회
     */
    fun getCategoriesByRegion(regionCode: String): List<String> {
        return allItems
            .filter { it.region == regionCode }
            .map { it.category }
            .distinct()
            .sorted()
    }
    
    /**
     * 특정 지역의 품목 목록 조회
     */
    fun getItemsByRegion(regionCode: String): List<LargeWasteItem> {
        return allItems.filter { it.region == regionCode }
    }
    
    /**
     * 특정 지역과 카테고리로 품목 조회
     */
    fun getItemsByCategory(regionCode: String, category: String): List<LargeWasteItem> {
        return allItems.filter { 
            it.region == regionCode && it.category == category 
        }
    }
    
    /**
     * 품목명으로 검색
     */
    fun searchItems(regionCode: String, query: String): List<LargeWasteItem> {
        if (query.isBlank()) return getItemsByRegion(regionCode)
        
        return allItems.filter { item ->
            item.region == regionCode && 
            (item.itemName.contains(query, ignoreCase = true) ||
             item.specification.contains(query, ignoreCase = true))
        }
    }
}
