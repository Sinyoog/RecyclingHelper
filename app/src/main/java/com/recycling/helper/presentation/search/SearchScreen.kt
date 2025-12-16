// app/src/main/java/com/recycling/helper/presentation/search/SearchScreen.kt
// 검색 화면 - 50+ 재활용품 + 상세 화면 연결

package com.recycling.helper.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.recycling.helper.data.stringResource
import com.recycling.helper.data.local.RecyclingDatabase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onItemClick: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { RecyclingDatabase.getDatabase(context) }
    
    var searchQuery by remember { mutableStateOf("") }
    var showDetailDialog by remember { mutableStateOf<RecyclingItem?>(null) }
    
    // 최근 검색어 (최대 3개)
    val recentSearches by database.searchHistoryDao().getRecentSearches(3)
        .collectAsState(initial = emptyList())
    
    // 50+ 재활용품 데이터
    val allItems = remember { getFullRecyclingItems() }
    
    // 6개 기본 카테고리
    val basicCategories = remember {
        listOf(
            "골판지" to "📦",
            "유리" to "🍾",
            "금속" to "🥫",
            "종이" to "📄",
            "플라스틱" to "♻️",
            "일반 쓰레기" to "🗑️"
        )
    }
    
    // 검색 결과
    val searchResults = remember(searchQuery, allItems) {
        if (searchQuery.isEmpty()) {
            emptyList()
        } else {
            allItems.filter { item ->
                item.mainKeyword.contains(searchQuery, ignoreCase = true) ||
                item.alternativeKeywords.any { it.contains(searchQuery, ignoreCase = true) } ||
                item.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    // 검색 기록 저장 함수
    fun saveSearch(query: String) {
        if (query.isNotBlank()) {
            scope.launch {
                database.searchHistoryDao().insertSearch(
                    com.recycling.helper.data.local.entity.SearchHistory(
                        query = query,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onClear = { searchQuery = "" },
                        onSearch = { saveSearch(searchQuery) }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, stringResource("back"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (searchQuery.isEmpty()) {
                // 최근 검색어
                if (recentSearches.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent Searches",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(recentSearches) { history ->
                        RecentSearchItem(
                            text = history.query,
                            onRemove = {
                                scope.launch {
                                    database.searchHistoryDao().deleteSearch(history)
                                }
                            },
                            onClick = {
                                searchQuery = history.query
                                saveSearch(history.query)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
                
                // 6개 기본 카테고리
                item {
                    Text(
                        text = "Popular Searches",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(basicCategories.withIndex().toList()) { (index, category) ->
                    PopularSearchItem(
                        number = index + 1,
                        text = category.first,
                        emoji = category.second,
                        onClick = {
                            searchQuery = category.first
                            saveSearch(category.first)
                        }
                    )
                }
            } else {
                // 검색 결과
                if (searchResults.isNotEmpty()) {
                    item {
                        Text(
                            text = "검색 결과 (${searchResults.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(searchResults) { item ->
                        SearchResultItem(
                            item = item,
                            onClick = {
                                saveSearch(item.mainKeyword)
                                showDetailDialog = item
                            }
                        )
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "검색 결과가 없습니다",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    
    // 상세 정보 다이얼로그
    showDetailDialog?.let { item ->
        ItemDetailDialog(
            item = item,
            onDismiss = { showDetailDialog = null }
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSearch: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search recyclable items") },
        leadingIcon = {
            Icon(Icons.Default.Search, "검색", tint = Color.White)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, "지우기", tint = Color.White)
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.primary,
            unfocusedContainerColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun RecentSearchItem(
    text: String,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    "삭제",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PopularSearchItem(
    number: Int,
    text: String,
    emoji: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$number",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            
            Text(
                text = emoji,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun SearchResultItem(
    item: RecyclingItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.mainKeyword,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                CategoryBadge(item.category)
            }
            if (item.alternativeKeywords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.alternativeKeywords.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(category: String) {
    val color = when (category) {
        "골판지" -> Color(0xFF8D6E63)
        "유리" -> Color(0xFF00BCD4)
        "금속" -> Color(0xFFFF9800)
        "종이" -> Color(0xFF8BC34A)
        "플라스틱" -> Color(0xFF2196F3)
        else -> Color.Gray
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ItemDetailDialog(
    item: RecyclingItem,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = item.mainKeyword,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryBadge(item.category)
                
                if (item.alternativeKeywords.isNotEmpty()) {
                    Text(
                        text = "다른 이름: ${item.alternativeKeywords.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Divider()
                
                Text(
                    text = "배출 방법",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = item.disposalMethod,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                if (item.notes.isNotEmpty()) {
                    Divider()
                    Text(
                        text = "주의사항",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE65100)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("확인")
            }
        }
    )
}

// 50+ 재활용품 전체 데이터
fun getFullRecyclingItems(): List<RecyclingItem> {
    return listOf(
        // 플라스틱
        RecyclingItem("투명 페트병", listOf("페트병", "생수병", "음료수병"), "플라스틱", 
            "라벨 제거 → 내용물 비우기 → 압착 → 뚜껑 닫기 → 배출", 
            "색깔 있는 페트병은 일반 쓰레기"),
        RecyclingItem("플라스틱 용기", listOf("용기", "플라스틱 통", "반찬통"), "플라스틱",
            "이물질 제거 → 물로 헹구기 → 배출", ""),
        RecyclingItem("비닐봉지", listOf("비닐", "쇼핑백", "과자봉지"), "플라스틱",
            "이물질 제거 → 투명 비닐만 재활용", "색깔 있는 비닐은 일반 쓰레기"),
        RecyclingItem("스티로폼", listOf("발포 스티렌", "완충재", "포장재"), "플라스틱",
            "이물질 제거 → 테이프 제거 → 깨끗한 것만 배출", ""),
        RecyclingItem("일회용 컵", listOf("플라스틱 컵", "테이크아웃 컵"), "플라스틱",
            "내용물 비우기 → 물로 헹구기 → 배출", ""),
        
        // 종이
        RecyclingItem("종이", listOf("A4용지", "신문지", "책"), "종이",
            "펼쳐서 끈으로 묶어 배출", "코팅된 종이는 일반 쓰레기"),
        RecyclingItem("골판지 상자", listOf("택배 상자", "종이 상자", "박스"), "골판지",
            "테이프 제거 → 펼치기 → 끈으로 묶어 배출", ""),
        RecyclingItem("우유팩", listOf("음료 팩", "종이팩", "두유팩"), "종이",
            "물로 헹구기 → 펼쳐서 말리기 → 따로 모아 배출", ""),
        RecyclingItem("신문", listOf("신문지", "잡지"), "종이",
            "펼쳐서 끈으로 묶어 배출", ""),
        RecyclingItem("종이컵", listOf("커피컵", "일회용컵"), "종이",
            "물로 헹구기 → 말리기 → 배출", ""),
        RecyclingItem("휴지", listOf("화장지", "티슈"), "종이",
            "사용한 휴지는 일반 쓰레기", "깨끗한 휴지만 재활용"),
        RecyclingItem("책", listOf("도서", "노트", "공책"), "종이",
            "비닐 커버 제거 → 펼쳐서 배출", ""),
        RecyclingItem("컵라면 용기", listOf("라면 용기", "컵라면", "용기면"), "종이",
            "물로 깨끗이 헹구기 → 펼치기 → 배출", "기름기가 많으면 일반 쓰레기"),
        
        // 유리
        RecyclingItem("유리병", listOf("술병", "음료병", "잼병"), "유리",
            "내용물 비우기 → 물로 헹구기 → 뚜껑 분리 → 배출", ""),
        RecyclingItem("깨진 유리", listOf("유리 파편", "유리병 파손"), "일반 쓰레기",
            "신문지에 싸서 일반 쓰레기로 배출", "재활용 불가"),
        RecyclingItem("화장품 병", listOf("향수병", "로션병"), "유리",
            "내용물 제거 → 깨끗이 씻기 → 배출", ""),
        
        // 금속
        RecyclingItem("캔", listOf("알루미늄캔", "철캔", "음료캔"), "금속",
            "내용물 비우기 → 물로 헹구기 → 압착 → 배출", ""),
        RecyclingItem("금속 뚜껑", listOf("병뚜껑", "캔 뚜껑"), "금속",
            "금속류와 함께 배출", ""),
        RecyclingItem("고철", listOf("철제품", "철사"), "금속",
            "끈으로 묶어 배출", ""),
        RecyclingItem("부탄가스", listOf("가스캔", "부탄가스통"), "금속",
            "구멍 뚫기 → 분리 배출", "폭발 위험 주의"),
        
        // 일반 쓰레기
        RecyclingItem("영수증", listOf("receipt", "감열지"), "일반 쓰레기",
            "일반 쓰레기로 배출", "재활용 불가"),
        RecyclingItem("랩", listOf("비닐랩", "식품랩"), "일반 쓰레기",
            "일반 쓰레기로 배출", "재활용 불가"),
        RecyclingItem("아이스팩", listOf("보냉팩", "냉각팩"), "일반 쓰레기",
            "물은 버리고 팩만 일반 쓰레기", "재활용 불가"),
        RecyclingItem("1회용 밴드", listOf("반창고", "밴드"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("마스크", listOf("일회용 마스크", "방역 마스크"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("기저귀", listOf("아기 기저귀", "성인 기저귀"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("담배꽁초", listOf("담배", "꽁초"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        
        // 음식물/기타
        RecyclingItem("음식물 쓰레기", listOf("음식물", "잔반", "음폐"), "일반 쓰레기",
            "물기 제거 → 음식물 쓰레기 전용 봉투", ""),
        RecyclingItem("과일 껍질", listOf("사과껍질", "바나나껍질"), "일반 쓰레기",
            "음식물 쓰레기로 배출", ""),
        RecyclingItem("채소", listOf("야채", "상한 채소"), "일반 쓰레기",
            "음식물 쓰레기로 배출", ""),
        RecyclingItem("생선뼈", listOf("닭뼈", "돼지뼈", "소뼈"), "일반 쓰레기",
            "일반 쓰레기로 배출", "딱딱한 뼈는 음식물 아님"),
        RecyclingItem("조개껍데기", listOf("굴껍질", "홍합껍질"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("계란 껍질", listOf("달걀 껍데기"), "일반 쓰레기",
            "음식물 쓰레기로 배출 가능", ""),
        RecyclingItem("커피 찌꺼기", listOf("원두 찌꺼기", "커피박"), "일반 쓰레기",
            "물기 제거 → 음식물 쓰레기", ""),
        RecyclingItem("티백", listOf("차 티백", "녹차 티백"), "일반 쓰레기",
            "실 제거 → 내용물은 음식물, 티백은 일반 쓰레기", ""),
        
        // 의류
        RecyclingItem("옷", listOf("의류", "헌옷", "낡은 옷"), "종이",
            "깨끗한 옷은 의류 수거함", "더러운 옷은 일반 쓰레기"),
        RecyclingItem("신발", listOf("운동화", "구두"), "일반 쓰레기",
            "재활용 불가 → 일반 쓰레기", ""),
        
        // 가전
        RecyclingItem("건전지", listOf("배터리", "AA배터리"), "금속",
            "배터리 전용 수거함", ""),
        RecyclingItem("형광등", listOf("전구", "LED"), "일반 쓰레기",
            "형광등 전용 수거함", "깨지지 않게 주의"),
        RecyclingItem("휴대폰", listOf("스마트폰", "핸드폰"), "금속",
            "전자제품 수거함", "개인정보 삭제"),
        
        // 기타
        RecyclingItem("고무장갑", listOf("위생장갑", "장갑"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("슬리퍼", listOf("실내화", "샌들"), "일반 쓰레기",
            "일반 쓰레기로 배출", ""),
        RecyclingItem("우산", listOf("양산", "장우산"), "일반 쓰레기",
            "천 분리 → 금속은 고철", ""),
        RecyclingItem("베개", listOf("방석", "쿠션"), "일반 쓰레기",
            "대형 폐기물", ""),
        RecyclingItem("화분", listOf("플라스틱 화분", "도자기 화분"), "일반 쓰레기",
            "흙 제거 → 종류별 분리", "")
    )
}

data class RecyclingItem(
    val mainKeyword: String,
    val alternativeKeywords: List<String>,
    val category: String,
    val disposalMethod: String = "배출 방법 정보 없음",
    val notes: String = ""
)
