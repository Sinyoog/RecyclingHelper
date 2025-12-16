// app/src/main/java/com/recycling/helper/data/LanguageManager.kt
// 전역 언어 설정 (Compose State 기반 - 전체 앱 리컴포지션)

package com.recycling.helper.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object LanguageManager {
    private const val PREFS_NAME = "app_settings"
    private const val KEY_LANGUAGE = "language"
    
    private val _currentLanguage = MutableStateFlow("한국어")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()
    
    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _currentLanguage.value = prefs.getString(KEY_LANGUAGE, "한국어") ?: "한국어"
    }
    
    fun setLanguage(context: Context, language: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
        _currentLanguage.value = language
    }
    
    fun isKorean(): Boolean = _currentLanguage.value == "한국어"
}

// 다국어 문자열 가져오기
@Composable
fun stringResource(key: String): String {
    val language by LanguageManager.currentLanguage.collectAsState()
    return Strings.get(key, language)
}

object Strings {
    fun get(key: String, language: String = "한국어"): String {
        return when (language) {
            "한국어" -> koreanStrings[key] ?: key
            "English" -> englishStrings[key] ?: key
            else -> key
        }
    }
    
    private val koreanStrings = mapOf(
        // 메인 화면
        "app_name" to "재활용 도우미",
        "camera" to "카메라",
        "scan_item" to "물품 스캔",
        "search" to "검색",
        "search_items" to "품목 검색",
        "statistics" to "통계",
        "view_stats" to "통계 보기",
        "settings" to "설정",
        "mode_general" to "일반 모드",
        "mode_expert" to "전문가 모드",
        
        // 검색 화면
        "search_placeholder" to "재활용 품목 검색",
        "recent_searches" to "최근 검색",
        "popular_searches" to "인기 검색어",
        "no_results" to "검색 결과가 없습니다",
        "recycling_method" to "재활용 방법",
        "detailed_method" to "상세 배출 방법",
        
        // 카메라/분석 화면
        "analyzing" to "분석 중...",
        "analysis_complete" to "분석 완료!",
        "detected_item" to "감지된 물품",
        "category" to "카테고리",
        "disposal_method" to "배출 방법",
        "take_photo" to "촬영",
        
        // 통계 화면
        "stats_title" to "재활용 통계",
        "total_items" to "총 재활용 품목",
        "this_month" to "이번 달",
        "items" to "개",
        
        // 설정 화면
        "settings_title" to "설정",
        "location_settings" to "지역 설정",
        "select_region" to "지역 선택",
        "language_settings" to "언어 설정",
        "language" to "언어",
        "app_info" to "앱 정보",
        "app_version" to "앱 버전",
        
        // 카테고리 (일반 모드)
        "category_plastic" to "플라스틱",
        "category_paper" to "종이류",
        "category_can_metal" to "캔/고철",
        "category_glass" to "유리병",
        "category_vinyl" to "비닐/필름",
        "category_special" to "특수/폐기물",
        
        // 카테고리 (전문가 모드)
        "category_pet_clear" to "고품질 플라스틱",
        "category_plastic_other" to "기타 플라스틱",
        "category_paper_standard" to "종이 (일반)",
        "category_paper_pack" to "종이팩/멸균팩",
        "category_glass_sorted" to "유리 (색상별)",
        "category_ewaste" to "폐가전/폐전지",
        "category_styrofoam" to "발포 스티렌",
        "category_non_recyclable" to "비재활용 잔재물",
        
        // 공통
        "back" to "뒤로가기",
        "close" to "닫기",
        "confirm" to "확인",
        "cancel" to "취소"
    )
    
    private val englishStrings = mapOf(
        // Main Screen
        "app_name" to "Recycling Helper",
        "camera" to "Camera",
        "scan_item" to "Scan Item",
        "search" to "Search",
        "search_items" to "Search Items",
        "statistics" to "Statistics",
        "view_stats" to "View Stats",
        "settings" to "Settings",
        "mode_general" to "General Mode",
        "mode_expert" to "Expert Mode",
        
        // Search Screen
        "search_placeholder" to "Search recyclable items",
        "recent_searches" to "Recent Searches",
        "popular_searches" to "Popular Searches",
        "no_results" to "No results found",
        "recycling_method" to "Recycling Method",
        "detailed_method" to "Detailed Disposal Method",
        
        // Camera/Analysis Screen
        "analyzing" to "Analyzing...",
        "analysis_complete" to "Analysis Complete!",
        "detected_item" to "Detected Item",
        "category" to "Category",
        "disposal_method" to "Disposal Method",
        "take_photo" to "Take Photo",
        
        // Statistics Screen
        "stats_title" to "Recycling Statistics",
        "total_items" to "Total Recycled Items",
        "this_month" to "This Month",
        "items" to "items",
        
        // Settings Screen
        "settings_title" to "Settings",
        "location_settings" to "Location Settings",
        "select_region" to "Select Region",
        "language_settings" to "Language Settings",
        "language" to "Language",
        "app_info" to "App Info",
        "app_version" to "App Version",
        
        // Categories (General Mode)
        "category_plastic" to "Plastics",
        "category_paper" to "Paper",
        "category_can_metal" to "Cans/Metals",
        "category_glass" to "Glass Bottles",
        "category_vinyl" to "Vinyl/Film",
        "category_special" to "Special/Waste",
        
        // Categories (Expert Mode)
        "category_pet_clear" to "High-Value Plastic",
        "category_plastic_other" to "Other Plastics",
        "category_paper_standard" to "Paper (Standard)",
        "category_paper_pack" to "Paper/Aseptic Cartons",
        "category_glass_sorted" to "Glass (Sorted)",
        "category_ewaste" to "E-Waste/Batteries",
        "category_styrofoam" to "Foamed Polystyrene",
        "category_non_recyclable" to "Non-Recyclable Waste",
        
        // Common
        "back" to "Back",
        "close" to "Close",
        "confirm" to "Confirm",
        "cancel" to "Cancel"
    )
}
