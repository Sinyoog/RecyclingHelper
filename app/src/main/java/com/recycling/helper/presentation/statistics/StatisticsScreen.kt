// app/src/main/java/com/recycling/helper/presentation/statistics/StatisticsScreen.kt
// 통계 화면 - 화살표 순환 (하루→1주일→한달) + 실시간 날짜 업데이트

package com.recycling.helper.presentation.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.recycling.helper.data.stringResource
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

enum class TimePeriod {
    DAY, WEEK, MONTH
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    appViewModel: com.recycling.helper.presentation.AppViewModel,
    onNavigateBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // 실시간 날짜 업데이트
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000) // 1분마다 체크
            currentTime = System.currentTimeMillis()
        }
    }
    
    // 시간 기간 상태 (하루 → 1주일 → 한달 순환)
    var timePeriod by remember { mutableStateOf(TimePeriod.DAY) }
    
    // 데이터베이스
    val database = remember { com.recycling.helper.data.local.RecyclingDatabase.getDatabase(context) }
    val allRecords by database.recyclingRecordDao().getAllRecords().collectAsState(initial = emptyList())
    val allRecordsV2 by database.recyclingRecordV2Dao().getAllRecords().collectAsState(initial = emptyList())
    
    // 현재 기간의 시작/끝 시간 계산 (실시간 반영)
    val (startTime, endTime) = remember(timePeriod, currentTime) {
        val now = Calendar.getInstance().apply {
            timeInMillis = currentTime
        }
        val start = Calendar.getInstance().apply {
            timeInMillis = currentTime
        }
        val end = Calendar.getInstance().apply {
            timeInMillis = currentTime
        }
        
        when (timePeriod) {
            TimePeriod.DAY -> {
                // 오늘: 00:00 ~ 23:59
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)
                
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
            TimePeriod.WEEK -> {
                // 이번 주: 월요일 ~ 일요일 (정확한 계산)
                // 현재 요일 확인
                val currentDayOfWeek = start.get(Calendar.DAY_OF_WEEK)
                
                // 월요일까지 되돌아가기
                val daysToMonday = when (currentDayOfWeek) {
                    Calendar.SUNDAY -> 6    // 일요일은 6일 전이 월요일
                    Calendar.MONDAY -> 0    // 월요일은 그대로
                    else -> currentDayOfWeek - Calendar.MONDAY  // 나머지
                }
                
                start.add(Calendar.DAY_OF_MONTH, -daysToMonday)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)
                
                // 일요일까지 (월요일 + 6일)
                end.timeInMillis = start.timeInMillis
                end.add(Calendar.DAY_OF_MONTH, 6)
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
            TimePeriod.MONTH -> {
                // 이번 달: 1일 ~ 말일
                start.set(Calendar.DAY_OF_MONTH, 1)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)
                
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
        }
        
        Pair(start.timeInMillis, end.timeInMillis)
    }
    
    // 기간 내 레코드 필터링 (두 테이블 합치기!)
    val filteredRecords = remember(allRecords, allRecordsV2, startTime, endTime) {
        allRecords.filter { it.timestamp in startTime..endTime }
    }
    
    val filteredRecordsV2 = remember(allRecordsV2, startTime, endTime) {
        allRecordsV2.filter { it.timestamp in startTime..endTime }
    }
    
    // 두 테이블 데이터 합쳐서 카테고리별 집계
    val categoryData = remember(filteredRecords, filteredRecordsV2) {
        // 기존 테이블 데이터
        val categoryMap = filteredRecords.groupBy { it.categoryGeneral }
            .mapValues { it.value.size }
            .toMutableMap()
        
        // 새 테이블 데이터 추가
        filteredRecordsV2.groupBy { it.itemName }
            .forEach { (itemName, records) ->
                val korean = when(itemName) {
                    "cardboard" -> "골판지"
                    "glass" -> "유리"
                    "metal" -> "금속"
                    "paper" -> "종이"
                    "plastic" -> "플라스틱"
                    "trash" -> "일반 쓰레기"
                    else -> itemName
                }
                categoryMap[korean] = (categoryMap[korean] ?: 0) + records.size
            }
        
        val colors = mapOf(
            "골판지" to Color(0xFF8D6E63),
            "유리" to Color(0xFF00BCD4),
            "금속" to Color(0xFFFF9800),
            "종이" to Color(0xFF8BC34A),
            "플라스틱" to Color(0xFF2196F3),
            "일반 쓰레기" to Color(0xFF757575)
        )
        
        categoryMap.map { (category, itemCount) ->
            CategoryData(
                name = category,
                count = itemCount,
                color = colors[category] ?: Color.Gray
            )
        }.sortedByDescending { it.count }
    }
    
    val totalItems = filteredRecords.size + filteredRecordsV2.size
    
    // 날짜 범위 표시 텍스트 (실시간 반영)
    val dateRangeText = remember(timePeriod, currentTime) {
        val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
        val now = Calendar.getInstance().apply {
            timeInMillis = currentTime
        }
        
        when (timePeriod) {
            TimePeriod.DAY -> {
                SimpleDateFormat("yyyy년 MM월 dd일", Locale.KOREAN).format(now.time)
            }
            TimePeriod.WEEK -> {
                val weekStart = Calendar.getInstance().apply {
                    timeInMillis = currentTime
                    
                    // 현재 요일 확인
                    val currentDayOfWeek = get(Calendar.DAY_OF_WEEK)
                    
                    // 월요일까지 되돌아가기
                    val daysToMonday = when (currentDayOfWeek) {
                        Calendar.SUNDAY -> 6
                        Calendar.MONDAY -> 0
                        else -> currentDayOfWeek - Calendar.MONDAY
                    }
                    
                    add(Calendar.DAY_OF_MONTH, -daysToMonday)
                }
                val weekEnd = Calendar.getInstance().apply {
                    timeInMillis = weekStart.timeInMillis
                    add(Calendar.DAY_OF_MONTH, 6)
                }
                "${dateFormat.format(weekStart.time)} - ${dateFormat.format(weekEnd.time)}"
            }
            TimePeriod.MONTH -> {
                SimpleDateFormat("yyyy년 MM월", Locale.KOREAN).format(now.time)
            }
        }
    }
    
    val periodLabel = remember(timePeriod) {
        when (timePeriod) {
            TimePeriod.DAY -> "오늘"
            TimePeriod.WEEK -> "이번 주"
            TimePeriod.MONTH -> "이번 달"
        }
    }
    
    // 화살표 클릭: 순환 (하루 → 1주일 → 한달 → 하루...)
    fun cycleTimePeriod() {
        timePeriod = when (timePeriod) {
            TimePeriod.DAY -> TimePeriod.WEEK
            TimePeriod.WEEK -> TimePeriod.MONTH
            TimePeriod.MONTH -> TimePeriod.DAY
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource("stats_title"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, stringResource("back"))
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 날짜 범위 + 화살표 (순환)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 날짜 표시 (중앙)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = dateRangeText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = periodLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                    
                    // 오른쪽 화살표 (항상 표시, 순환)
                    IconButton(onClick = { cycleTimePeriod() }) {
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            "다음 기간",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            
            // 총계
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (timePeriod) {
                            TimePeriod.DAY -> "Today"
                            TimePeriod.WEEK -> "This Week"
                            TimePeriod.MONTH -> "This Month"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$totalItems",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "items",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
            
            // 도넛 차트
            if (totalItems > 0) {
                DonutChart(
                    data = categoryData,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "데이터가 없습니다",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 카테고리별 상세
            Text(
                text = "카테고리별 상세",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            if (categoryData.isNotEmpty()) {
                categoryData.forEach { category ->
                    CategoryItem(
                        data = category,
                        total = totalItems
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Gray)
                            )
                            Text(
                                text = "데이터 없음",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Text(
                            text = "0%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    data: List<CategoryData>,
    modifier: Modifier = Modifier
) {
    val total = data.sumOf { it.count }
    if (total == 0) return
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = size.minDimension / 2.5f
            val strokeWidth = radius * 0.4f
            
            var startAngle = -90f
            
            data.forEach { category ->
                val sweepAngle = (category.count.toFloat() / total) * 360f
                
                drawArc(
                    color = category.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(centerX - radius, centerY - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                
                startAngle += sweepAngle
            }
        }
    }
}

@Composable
fun CategoryItem(
    data: CategoryData,
    total: Int
) {
    val percentage = if (total > 0) (data.count.toFloat() / total * 100).toInt() else 0
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(data.color)
                )
                Text(
                    text = data.name,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

data class CategoryData(
    val name: String,
    val count: Int,
    val color: Color
)
