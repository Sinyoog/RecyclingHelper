// app/src/main/java/com/recycling/helper/presentation/guide/GuideScreen.kt
// 쓰레기 분리 배출 가이드 (음식물/일반/재활용)

package com.recycling.helper.presentation.guide

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("음식물 쓰레기", "일반 쓰레기", "재활용품")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "쓰레기 분리 배출 가이드",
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
        ) {
            // 탭
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
            
            // 내용
            when (selectedTab) {
                0 -> FoodWasteGuide()
                1 -> GeneralWasteGuide()
                2 -> RecyclableGuide()
            }
        }
    }
}

@Composable
fun FoodWasteGuide() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideSection(
            emoji = "🍚",
            title = "음식물 쓰레기란?",
            content = "동물이 먹을 수 있거나 비료로 재활용이 가능한 것을 의미합니다.",
            color = Color(0xFF4CAF50)
        )
        
        GuideSection(
            emoji = "✅",
            title = "음식물 쓰레기 (배출 가능)",
            content = "• 밥, 국, 면\n• 채소, 과일의 무른 부분\n• 빵류\n\n💡 물기를 최대한 제거하고 버립니다.",
            color = Color(0xFF8BC34A)
        )
        
        GuideSection(
            emoji = "❌",
            title = "일반 쓰레기로 버려야 하는 것",
            content = "**뼈/껍데기**\n닭 뼈, 돼지 뼈, 소 뼈, 생선 뼈, 조개 껍데기, 계란 껍데기\n→ 분쇄 시설에 손상을 줌\n\n" +
                    "**단단한 씨앗/껍질**\n복숭아 씨, 감 씨, 아보카도 씨, 파인애플 껍질\n→ 분쇄가 어렵고 섬유질이 많음\n\n" +
                    "**차/찌꺼기**\n티백, 커피 찌꺼기, 한약재 찌꺼기\n→ 영양분이 거의 없음\n\n" +
                    "**염분이 많은 것**\n장류 (고추장, 된장), 염분 많은 김치\n→ 염분이 너무 높음\n\n" +
                    "**기타**\n이쑤시개, 비계/내장, 마늘대/옥수수대",
            color = Color(0xFFF44336)
        )
        
        GuideSection(
            emoji = "🤔",
            title = "판단 기준",
            content = "\"내 손으로 잘게 부술 수 있고 동물이 먹을 수 있는 것인가?\"\n\n" +
                    "→ 뼈, 껍데기 등 딱딱한 것은 일반 쓰레기입니다.",
            color = MaterialTheme.colorScheme.primaryContainer
        )
    }
}

@Composable
fun GeneralWasteGuide() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideSection(
            emoji = "🗑️",
            title = "일반 쓰레기란?",
            content = "음식물 쓰레기나 재활용품으로 분류되지 않는 모든 폐기물입니다.",
            color = Color(0xFF9E9E9E)
        )
        
        GuideSection(
            emoji = "📦",
            title = "버리는 방법",
            content = "1. 음식물 쓰레기 제외 품목 (뼈, 껍데기, 씨앗 등)을 종량제 봉투에 담아 배출\n\n" +
                    "2. 깨지거나 위험한 물건 (깨진 유리 등)은 신문지로 싸서 안전하게 배출\n\n" +
                    "3. 종량제 봉투는 지자체에서 구매",
            color = MaterialTheme.colorScheme.surfaceVariant
        )
        
        GuideSection(
            emoji = "⚠️",
            title = "일반 쓰레기 예시",
            content = "• 음식물 쓰레기 제외 품목 (뼈, 껍데기)\n" +
                    "• 영수증, 감열지, 코팅된 종이\n" +
                    "• 칫솔, CD/DVD, 알루미늄 호일\n" +
                    "• 담배꽁초, 마스크\n" +
                    "• 깨진 유리, 도자기\n" +
                    "• 물티슈, 기저귀\n" +
                    "• 플라스틱 장난감 (복합 재질)",
            color = MaterialTheme.colorScheme.errorContainer
        )
    }
}

@Composable
fun RecyclableGuide() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GuideSection(
            emoji = "♻️",
            title = "재활용품이란?",
            content = "종류별로 분리하고, 내용물을 비우고, 깨끗하게 세척하여 배출하는 것이 중요합니다.",
            color = Color(0xFF2196F3)
        )
        
        GuideSection(
            emoji = "📄",
            title = "종이류",
            content = "**버리는 방법**\n물기에 젖지 않게 묶거나 상자에 담아 배출\n\n" +
                    "**주의 사항**\n❌ 코팅된 종이 (영수증)\n❌ 젖은 종이, 휴지\n❌ 벽지",
            color = Color(0xFF8D6E63)
        )
        
        GuideSection(
            emoji = "🍶",
            title = "플라스틱/비닐",
            content = "**버리는 방법**\n내용물을 비우고 깨끗이 헹군 후 배출\n\n" +
                    "**주의 사항**\n❌ 이물질이 묻은 비닐\n❌ 색이 진한 플라스틱 (오염된 것)",
            color = Color(0xFF2196F3)
        )
        
        GuideSection(
            emoji = "🥫",
            title = "캔/고철",
            content = "**버리는 방법**\n내용물을 비우고 압착하여 배출\n\n" +
                    "**주의 사항**\n⚠️ 부탄가스/살충제 용기는 구멍을 뚫어 내용물 완전 제거",
            color = Color(0xFF9E9E9E)
        )
        
        GuideSection(
            emoji = "🍾",
            title = "유리병",
            content = "**버리는 방법**\n내용물을 비우고 뚜껑(재질별 분리)을 제거 후 배출\n\n" +
                    "**주의 사항**\n❌ 깨진 유리나 도자기\n❌ 거울, 내열 유리 식기",
            color = Color(0xFF4CAF50)
        )
        
        GuideSection(
            emoji = "💡",
            title = "재활용 3원칙",
            content = "1️⃣ 비운다: 내용물을 완전히 비웁니다\n\n" +
                    "2️⃣ 헹군다: 깨끗이 씻어서 말립니다\n\n" +
                    "3️⃣ 분리한다: 재질별로 분리하여 배출합니다",
            color = MaterialTheme.colorScheme.tertiaryContainer
        )
    }
}

@Composable
fun GuideSection(
    emoji: String,
    title: String,
    content: String,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.2f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight.times(1.6f)
            )
        }
    }
}
