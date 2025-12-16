// app/src/main/java/com/recycling/helper/presentation/settings/SettingsScreen.kt
// 설정 화면 (저장 기능 포함)

package com.recycling.helper.presentation.settings

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.recycling.helper.utils.LocationHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLargeWasteFee: () -> Unit = {},
    onThemeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    val locationHelper = remember { LocationHelper(context) }
    val scope = rememberCoroutineScope()
    
    // 위치 권한
    val locationPermissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )
    
    var selectedLanguage by remember { mutableStateOf(prefs.getString("language", "한국어") ?: "한국어") }
    var selectedProvince by remember { mutableStateOf(prefs.getString("province", "서울특별시") ?: "서울특별시") }
    var selectedDistrict by remember { mutableStateOf(prefs.getString("district", "강남구") ?: "강남구") }
    var isDarkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", false)) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showProvinceDialog by remember { mutableStateOf(false) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    
    // 설정 저장 함수
    fun saveSettings() {
        prefs.edit().apply {
            putString("language", selectedLanguage)
            putString("province", selectedProvince)
            putString("district", selectedDistrict)
            apply()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedLanguage == "한국어") "설정" else "Settings",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "뒤로가기")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 지역 설정 섹션
            SettingsSectionHeader(
                text = if (selectedLanguage == "한국어") "지역 설정" else "Location Settings"
            )
            
            // GPS 자동 감지 버튼
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable {
                        android.util.Log.d("SettingsScreen", "🔥 GPS 버튼 클릭!")
                        
                        // 권한 확인
                        if (locationPermissionState.status.isGranted) {
                            android.util.Log.d("SettingsScreen", "✅ 권한 있음")
                            // 권한 있음 → GPS 감지
                            scope.launch {
                                android.util.Log.d("SettingsScreen", "GPS 감지 시작...")
                                
                                val locationName = locationHelper.getCurrentLocationName()
                                
                                android.util.Log.d("SettingsScreen", "감지된 위치: $locationName")
                                
                                if (locationName != null) {
                                    android.util.Log.d("SettingsScreen", "🔍 감지된 위치: $locationName")
                                    
                                    var isMatched = false
                                    
                                    // 지역명 매핑
                                    when {
                                        locationName.contains("서울") -> {
                                            selectedProvince = "서울특별시"
                                            selectedDistrict = "강남구"
                                            isMatched = true
                                        }
                                        locationName.contains("부산") -> {
                                            selectedProvince = "부산광역시"
                                            selectedDistrict = "해운대구"
                                            isMatched = true
                                        }
                                        locationName.contains("대구") -> {
                                            selectedProvince = "대구광역시"
                                            selectedDistrict = "중구"
                                            isMatched = true
                                        }
                                        locationName.contains("인천") -> {
                                            selectedProvince = "인천광역시"
                                            selectedDistrict = "남동구"
                                            isMatched = true
                                        }
                                        locationName.contains("광주") -> {
                                            selectedProvince = "광주광역시"
                                            selectedDistrict = "동구"
                                            isMatched = true
                                        }
                                        locationName.contains("대전") -> {
                                            selectedProvince = "대전광역시"
                                            selectedDistrict = "중구"
                                            isMatched = true
                                        }
                                        locationName.contains("울산") -> {
                                            selectedProvince = "울산광역시"
                                            selectedDistrict = "남구"
                                            isMatched = true
                                        }
                                        locationName.contains("세종") -> {
                                            selectedProvince = "세종특별자치시"
                                            selectedDistrict = "세종시"
                                            isMatched = true
                                        }
                                        // 경기도 전체 시/군
                                        locationName.contains("수원") || locationName.contains("성남") ||
                                        locationName.contains("고양") || locationName.contains("용인") ||
                                        locationName.contains("부천") || locationName.contains("안산") ||
                                        locationName.contains("안양") || locationName.contains("남양주") ||
                                        locationName.contains("화성") || locationName.contains("평택") ||
                                        locationName.contains("의정부") || locationName.contains("시흥") ||
                                        locationName.contains("파주") || locationName.contains("김포") ||
                                        locationName.contains("광명") || locationName.contains("광주") ||
                                        locationName.contains("군포") || locationName.contains("하남") ||
                                        locationName.contains("오산") || locationName.contains("양주") ||
                                        locationName.contains("이천") || locationName.contains("구리") ||
                                        locationName.contains("안성") || locationName.contains("포천") ||
                                        locationName.contains("의왕") || locationName.contains("양평") ||
                                        locationName.contains("여주") || locationName.contains("동두천") ||
                                        locationName.contains("과천") || locationName.contains("가평") ||
                                        locationName.contains("연천") -> {
                                            selectedProvince = "경기도"
                                            selectedDistrict = "수원시"
                                            isMatched = true
                                        }
                                        // 강원도 전체 시/군
                                        locationName.contains("춘천") || locationName.contains("원주") ||
                                        locationName.contains("강릉") || locationName.contains("동해") ||
                                        locationName.contains("태백") || locationName.contains("속초") ||
                                        locationName.contains("삼척") || locationName.contains("홍천") ||
                                        locationName.contains("횡성") || locationName.contains("영월") ||
                                        locationName.contains("평창") || locationName.contains("정선") ||
                                        locationName.contains("철원") || locationName.contains("화천") ||
                                        locationName.contains("양구") || locationName.contains("인제") ||
                                        locationName.contains("고성") || locationName.contains("양양") -> {
                                            selectedProvince = "강원도"
                                            selectedDistrict = "춘천시"
                                            isMatched = true
                                        }
                                        // 충청북도 전체 시/군
                                        locationName.contains("청주") || locationName.contains("충주") ||
                                        locationName.contains("제천") || locationName.contains("보은") ||
                                        locationName.contains("옥천") || locationName.contains("영동") ||
                                        locationName.contains("증평") || locationName.contains("진천") ||
                                        locationName.contains("괴산") || locationName.contains("음성") ||
                                        locationName.contains("단양") -> {
                                            selectedProvince = "충청북도"
                                            selectedDistrict = "청주시"
                                            isMatched = true
                                        }
                                        // 충청남도 전체 시/군
                                        locationName.contains("천안") || locationName.contains("공주") ||
                                        locationName.contains("보령") || locationName.contains("아산") ||
                                        locationName.contains("서산") || locationName.contains("논산") ||
                                        locationName.contains("계룡") || locationName.contains("당진") ||
                                        locationName.contains("금산") || locationName.contains("부여") ||
                                        locationName.contains("서천") || locationName.contains("청양") ||
                                        locationName.contains("홍성") || locationName.contains("예산") ||
                                        locationName.contains("태안") -> {
                                            selectedProvince = "충청남도"
                                            selectedDistrict = "천안시"
                                            isMatched = true
                                        }
                                        // 전라북도 전체 시/군
                                        locationName.contains("전주") || locationName.contains("군산") ||
                                        locationName.contains("익산") || locationName.contains("정읍") ||
                                        locationName.contains("남원") || locationName.contains("김제") ||
                                        locationName.contains("완주") || locationName.contains("진안") ||
                                        locationName.contains("무주") || locationName.contains("장수") ||
                                        locationName.contains("임실") || locationName.contains("순창") ||
                                        locationName.contains("고창") || locationName.contains("부안") -> {
                                            selectedProvince = "전라북도"
                                            selectedDistrict = "전주시"
                                            isMatched = true
                                        }
                                        // 전라남도 전체 시/군
                                        locationName.contains("목포") || locationName.contains("여수") ||
                                        locationName.contains("순천") || locationName.contains("나주") ||
                                        locationName.contains("광양") || locationName.contains("담양") ||
                                        locationName.contains("곡성") || locationName.contains("구례") ||
                                        locationName.contains("고흥") || locationName.contains("보성") ||
                                        locationName.contains("화순") || locationName.contains("장흥") ||
                                        locationName.contains("강진") || locationName.contains("해남") ||
                                        locationName.contains("영암") || locationName.contains("무안") ||
                                        locationName.contains("함평") || locationName.contains("영광") ||
                                        locationName.contains("장성") || locationName.contains("완도") ||
                                        locationName.contains("진도") || locationName.contains("신안") -> {
                                            selectedProvince = "전라남도"
                                            selectedDistrict = "목포시"
                                            isMatched = true
                                        }
                                        // 경상북도 전체 시/군
                                        locationName.contains("포항") || locationName.contains("경주") ||
                                        locationName.contains("김천") || locationName.contains("안동") ||
                                        locationName.contains("구미") || locationName.contains("영주") ||
                                        locationName.contains("영천") || locationName.contains("상주") ||
                                        locationName.contains("문경") || locationName.contains("경산") ||
                                        locationName.contains("군위") || locationName.contains("의성") ||
                                        locationName.contains("청송") || locationName.contains("영양") ||
                                        locationName.contains("영덕") || locationName.contains("청도") ||
                                        locationName.contains("고령") || locationName.contains("성주") ||
                                        locationName.contains("칠곡") || locationName.contains("예천") ||
                                        locationName.contains("봉화") || locationName.contains("울진") ||
                                        locationName.contains("울릉") -> {
                                            selectedProvince = "경상북도"
                                            selectedDistrict = "포항시"
                                            isMatched = true
                                        }
                                        // 경상남도 전체 시/군
                                        locationName.contains("창원") || locationName.contains("진주") ||
                                        locationName.contains("통영") || locationName.contains("사천") ||
                                        locationName.contains("김해") || locationName.contains("밀양") ||
                                        locationName.contains("거제") || locationName.contains("양산") ||
                                        locationName.contains("의령") || locationName.contains("함안") ||
                                        locationName.contains("창녕") || locationName.contains("고성") ||
                                        locationName.contains("남해") || locationName.contains("하동") ||
                                        locationName.contains("산청") || locationName.contains("함양") ||
                                        locationName.contains("거창") || locationName.contains("합천") -> {
                                            selectedProvince = "경상남도"
                                            selectedDistrict = "창원시"
                                            isMatched = true
                                        }
                                        // 제주도
                                        locationName.contains("제주") || locationName.contains("서귀포") -> {
                                            selectedProvince = "제주특별자치도"
                                            selectedDistrict = "제주시"
                                            isMatched = true
                                        }
                                        else -> {
                                            android.util.Log.e("SettingsScreen", "❌ 매칭 실패: $locationName")
                                        }
                                    }
                                    
                                    if (isMatched) {
                                        saveSettings()
                                        android.util.Log.d("SettingsScreen", "✅ GPS 설정 완료: $selectedProvince $selectedDistrict")
                                    }
                                } else {
                                    android.util.Log.e("SettingsScreen", "❌ 위치 감지 실패")
                                }
                            }
                        } else {
                            // 권한 없음 → 권한 요청
                            android.util.Log.d("SettingsScreen", "❌ 권한 없음 → 권한 요청")
                            locationPermissionState.launchPermissionRequest()
                        }
                    },
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedLanguage == "한국어") "📍 현재 위치로 설정" else "📍 Set Current Location",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedLanguage == "한국어") "GPS로 자동 감지" else "Auto-detect with GPS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "지역 선택" else "Select Region",
                subtitle = "$selectedProvince $selectedDistrict",
                onClick = { showProvinceDialog = true }
            )
            
            Divider()
            
            // 언어 설정 섹션
            SettingsSectionHeader(
                text = if (selectedLanguage == "한국어") "언어 설정" else "Language Settings"
            )
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "언어" else "Language",
                subtitle = selectedLanguage,
                onClick = { showLanguageDialog = true }
            )
            
            Divider()
            
            // 화면 설정 섹션
            SettingsSectionHeader(
                text = if (selectedLanguage == "한국어") "화면 설정" else "Display Settings"
            )
            
            SettingsItemWithSwitch(
                title = if (selectedLanguage == "한국어") "다크 모드" else "Dark Mode",
                subtitle = if (selectedLanguage == "한국어") 
                    (if (isDarkMode) "켜짐" else "꺼짐") 
                else 
                    (if (isDarkMode) "On" else "Off"),
                checked = isDarkMode,
                onCheckedChange = { enabled ->
                    isDarkMode = enabled
                    prefs.edit().putBoolean("dark_mode", enabled).apply()
                    onThemeChange(enabled)
                }
            )
            
            Divider()
            
            // 앱 정보 섹션
            SettingsSectionHeader(
                text = if (selectedLanguage == "한국어") "앱 정보" else "App Info"
            )
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "앱 버전" else "App Version",
                subtitle = "1.0.0",
                onClick = { }
            )
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "개인정보 처리방침" else "Privacy Policy",
                subtitle = "",
                onClick = { }
            )
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "이용약관" else "Terms of Service",
                subtitle = "",
                onClick = { }
            )
            
            SettingsItem(
                title = if (selectedLanguage == "한국어") "대형폐기물 수수료 기준표" else "Large Waste Fee Table",
                subtitle = if (selectedLanguage == "한국어") "지역별 수수료 조회" else "Check regional fees",
                onClick = onNavigateToLargeWasteFee
            )
        }
        
        // 언어 선택 다이얼로그
        if (showLanguageDialog) {
            LanguageSelectionDialog(
                currentLanguage = selectedLanguage,
                onLanguageSelected = { 
                    selectedLanguage = it
                    saveSettings()  // 저장
                    showLanguageDialog = false
                },
                onDismiss = { showLanguageDialog = false }
            )
        }
        
        // 시/도 선택 다이얼로그
        if (showProvinceDialog) {
            ProvinceSelectionDialog(
                currentProvince = selectedProvince,
                onProvinceSelected = { 
                    selectedProvince = it
                    showProvinceDialog = false
                    showDistrictDialog = true
                },
                onDismiss = { showProvinceDialog = false },
                language = selectedLanguage
            )
        }
        
        // 구/군 선택 다이얼로그
        if (showDistrictDialog) {
            DistrictSelectionDialog(
                province = selectedProvince,
                currentDistrict = selectedDistrict,
                onDistrictSelected = { 
                    selectedDistrict = it
                    saveSettings()  // 저장
                    showDistrictDialog = false
                },
                onDismiss = { showDistrictDialog = false },
                language = selectedLanguage
            )
        }
    }
}

@Composable
fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SettingsItemWithSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("언어 선택 / Select Language") },
        text = {
            Column {
                LanguageOption("한국어", currentLanguage, onLanguageSelected)
                LanguageOption("English", currentLanguage, onLanguageSelected)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (currentLanguage == "한국어") "닫기" else "Close")
            }
        }
    )
}

@Composable
fun LanguageOption(
    language: String,
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLanguageSelected(language) }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = language,
            style = MaterialTheme.typography.bodyLarge
        )
        if (language == currentLanguage) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "선택됨",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ProvinceSelectionDialog(
    currentProvince: String,
    onProvinceSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    language: String
) {
    val provinces = listOf(
        "서울특별시", "부산광역시", "대구광역시", "인천광역시",
        "광주광역시", "대전광역시", "울산광역시", "세종특별자치시",
        "경기도", "강원도", "충청북도", "충청남도",
        "전라북도", "전라남도", "경상북도", "경상남도", "제주특별자치도"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (language == "한국어") "지역 선택" else "Select Region") },
        text = {
            LazyColumn(
                modifier = Modifier.height(400.dp)
            ) {
                items(provinces) { province ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProvinceSelected(province) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = province,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (province == currentProvince) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "선택됨",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == "한국어") "취소" else "Cancel")
            }
        }
    )
}

@Composable
fun DistrictSelectionDialog(
    province: String,
    currentDistrict: String,
    onDistrictSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    language: String
) {
    val districts = getDistrictsForProvince(province)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (language == "한국어") "$province 구/군 선택" else "Select District") },
        text = {
            LazyColumn(
                modifier = Modifier.height(400.dp)
            ) {
                items(districts) { district ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDistrictSelected(district) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = district,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (district == currentDistrict) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "선택됨",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == "한국어") "완료" else "Done")
            }
        }
    )
}

fun getDistrictsForProvince(province: String): List<String> {
    return when (province) {
        "서울특별시" -> listOf(
            "강남구", "강동구", "강북구", "강서구", "관악구",
            "광진구", "구로구", "금천구", "노원구", "도봉구",
            "동대문구", "동작구", "마포구", "서대문구", "서초구",
            "성동구", "성북구", "송파구", "양천구", "영등포구",
            "용산구", "은평구", "종로구", "중구", "중랑구"
        )
        "부산광역시" -> listOf(
            "강서구", "금정구", "기장군", "남구", "동구",
            "동래구", "부산진구", "북구", "사상구", "사하구",
            "서구", "수영구", "연제구", "영도구", "중구", "해운대구"
        )
        "대구광역시" -> listOf(
            "남구", "달서구", "달성군", "동구", "북구",
            "서구", "수성구", "중구"
        )
        "인천광역시" -> listOf(
            "강화군", "계양구", "남동구", "동구", "미추홀구",
            "부평구", "서구", "연수구", "옹진군", "중구"
        )
        "광주광역시" -> listOf(
            "광산구", "남구", "동구", "북구", "서구"
        )
        "대전광역시" -> listOf(
            "대덕구", "동구", "서구", "유성구", "중구"
        )
        "울산광역시" -> listOf(
            "남구", "동구", "북구", "울주군", "중구"
        )
        "세종특별자치시" -> listOf("세종시")
        "경기도" -> listOf(
            "가평군", "고양시", "과천시", "광명시", "광주시",
            "구리시", "군포시", "김포시", "남양주시", "동두천시",
            "부천시", "성남시", "수원시", "시흥시", "안산시",
            "안성시", "안양시", "양주시", "양평군", "여주시",
            "연천군", "오산시", "용인시", "의왕시", "의정부시",
            "이천시", "파주시", "평택시", "포천시", "하남시", "화성시"
        )
        "강원도" -> listOf(
            "강릉시", "고성군", "동해시", "삼척시", "속초시",
            "양구군", "양양군", "영월군", "원주시", "인제군",
            "정선군", "철원군", "춘천시", "태백시", "평창군",
            "홍천군", "화천군", "횡성군"
        )
        else -> listOf("전체")
    }
}
