// app/src/main/java/com/recycling/helper/presentation/largewaste/LargeWasteFeeViewModel.kt
// 대형폐기물 수수료 ViewModel

package com.recycling.helper.presentation.largewaste

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recycling.helper.data.LargeWasteData
import com.recycling.helper.domain.model.LargeWasteItem
import com.recycling.helper.domain.model.SupportedRegions
import com.recycling.helper.utils.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 대형폐기물 수수료 UI 상태
 */
data class LargeWasteFeeUiState(
    val selectedRegion: String = "서울_종로구",
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val items: List<LargeWasteItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = false
)

class LargeWasteFeeViewModel(private val context: Context) : ViewModel() {
    
    private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    private val locationHelper = LocationHelper(context)
    private val _uiState = MutableStateFlow(LargeWasteFeeUiState())
    val uiState: StateFlow<LargeWasteFeeUiState> = _uiState.asStateFlow()
    
    init {
        // SharedPreferences에서 지역 정보 로드
        loadRegionFromSettings()
        loadData()
    }
    
    /**
     * SharedPreferences에서 지역 정보 로드
     */
    private fun loadRegionFromSettings() {
        val province = prefs.getString("province", "서울특별시") ?: "서울특별시"
        val district = prefs.getString("district", "종로구") ?: "종로구"
        
        // "서울특별시 종로구" -> "서울_종로구" 형식으로 변환
        val regionCode = convertToRegionCode(province, district)
        
        _uiState.value = _uiState.value.copy(selectedRegion = regionCode)
    }
    
    /**
     * 지역 이름을 코드로 변환
     */
    private fun convertToRegionCode(province: String, district: String): String {
        // "서울특별시" -> "서울"
        val provinceShort = when {
            province.contains("서울") -> "서울"
            province.contains("부산") -> "부산"
            province.contains("경기") -> "경기"
            province.contains("대구") -> "대구"
            province.contains("인천") -> "인천"
            province.contains("광주") -> "광주"
            province.contains("대전") -> "대전"
            province.contains("울산") -> "울산"
            province.contains("세종") -> "세종"
            else -> province.replace("특별시", "").replace("광역시", "").replace("도", "")
        }
        
        // 구/군/시 그대로 유지
        val districtClean = district
        
        val regionCode = "${provinceShort}_${districtClean}"
        
        // 변환된 지역 코드를 그대로 반환 (데이터 없어도 OK)
        return regionCode
    }
    
    /**
     * 지역 선택
     */
    fun selectRegion(regionCode: String) {
        _uiState.value = _uiState.value.copy(
            selectedRegion = regionCode,
            searchQuery = "",
            selectedCategory = null
        )
        loadData()
    }
    
    /**
     * 검색어 입력
     */
    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        filterItems()
    }
    
    /**
     * 카테고리 선택
     */
    fun selectCategory(category: String?) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            searchQuery = ""
        )
        filterItems()
    }
    
    /**
     * 데이터 로드
     */
    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val regionCode = _uiState.value.selectedRegion
            val categories = LargeWasteData.getCategoriesByRegion(regionCode)
            val items = LargeWasteData.getItemsByRegion(regionCode)
            
            _uiState.value = _uiState.value.copy(
                categories = categories,
                items = items,
                isLoading = false
            )
        }
    }
    
    /**
     * 품목 필터링
     */
    private fun filterItems() {
        viewModelScope.launch {
            val regionCode = _uiState.value.selectedRegion
            val query = _uiState.value.searchQuery
            val category = _uiState.value.selectedCategory
            
            val items = when {
                // 검색어가 있으면 검색
                query.isNotBlank() -> LargeWasteData.searchItems(regionCode, query)
                // 카테고리 선택되어 있으면 카테고리별 필터
                category != null -> LargeWasteData.getItemsByCategory(regionCode, category)
                // 전체 보기
                else -> LargeWasteData.getItemsByRegion(regionCode)
            }
            
            _uiState.value = _uiState.value.copy(items = items)
        }
    }
    
    /**
     * 검색 초기화
     */
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            selectedCategory = null
        )
        loadData()
    }
    
    /**
     * GPS로 현재 위치 감지 후 지역 설정
     */
    fun detectLocationAndSetRegion() {
        viewModelScope.launch {
            if (!locationHelper.hasLocationPermission()) {
                android.util.Log.e("LargeWasteFeeViewModel", "위치 권한 없음")
                return@launch
            }
            
            val regionCode = locationHelper.getCurrentRegionCode()
            val locationName = locationHelper.getCurrentLocationName()
            
            if (regionCode != null) {
                // 지역 코드 찾았으면 설정
                val fullRegionCode = "${regionCode}_default"
                _uiState.value = _uiState.value.copy(selectedRegion = fullRegionCode)
                loadData()
                
                android.util.Log.d("LargeWasteFeeViewModel", "✅ 위치 감지: $locationName -> $fullRegionCode")
            } else {
                android.util.Log.e("LargeWasteFeeViewModel", "❌ 위치 감지 실패")
            }
        }
    }
}
