// app/src/main/java/com/recycling/helper/data/local/dao/RecyclingRecordDao.kt
// 재활용 기록 데이터베이스 접근 객체

package com.recycling.helper.data.local.dao

import androidx.room.*
import com.recycling.helper.data.local.entity.RecyclingRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface RecyclingRecordDao {
    
    /**
     * 새 기록 추가
     */
    @Insert
    suspend fun insert(record: RecyclingRecord): Long
    
    /**
     * 모든 기록 조회 (최신순)
     */
    @Query("SELECT * FROM recycling_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<RecyclingRecord>>
    
    /**
     * 특정 주의 기록 조회
     */
    @Query("""
        SELECT * FROM recycling_records 
        WHERE year = :year AND weekOfYear = :weekOfYear 
        ORDER BY timestamp DESC
    """)
    fun getRecordsByWeek(year: Int, weekOfYear: Int): Flow<List<RecyclingRecord>>
    
    /**
     * 특정 월의 기록 조회
     */
    @Query("""
        SELECT * FROM recycling_records 
        WHERE year = :year AND month = :month 
        ORDER BY timestamp DESC
    """)
    fun getRecordsByMonth(year: Int, month: Int): Flow<List<RecyclingRecord>>
    
    /**
     * 카테고리별 통계 (주간)
     */
    @Query("""
        SELECT categoryGeneral, COUNT(*) as count 
        FROM recycling_records 
        WHERE year = :year AND weekOfYear = :weekOfYear 
        GROUP BY categoryGeneral
        ORDER BY count DESC
    """)
    suspend fun getWeeklyCategoryStats(year: Int, weekOfYear: Int): List<CategoryStat>
    
    /**
     * 카테고리별 통계 (월간)
     */
    @Query("""
        SELECT categoryGeneral, COUNT(*) as count 
        FROM recycling_records 
        WHERE year = :year AND month = :month 
        GROUP BY categoryGeneral
        ORDER BY count DESC
    """)
    suspend fun getMonthlyCategoryStats(year: Int, month: Int): List<CategoryStat>
    
    /**
     * 전문가 모드 카테고리별 통계 (주간)
     */
    @Query("""
        SELECT categoryExpert, COUNT(*) as count 
        FROM recycling_records 
        WHERE year = :year AND weekOfYear = :weekOfYear AND categoryExpert IS NOT NULL
        GROUP BY categoryExpert
        ORDER BY count DESC
    """)
    suspend fun getWeeklyExpertCategoryStats(year: Int, weekOfYear: Int): List<ExpertCategoryStat>
    
    /**
     * 전문가 모드 카테고리별 통계 (월간)
     */
    @Query("""
        SELECT categoryExpert, COUNT(*) as count 
        FROM recycling_records 
        WHERE year = :year AND month = :month AND categoryExpert IS NOT NULL
        GROUP BY categoryExpert
        ORDER BY count DESC
    """)
    suspend fun getMonthlyExpertCategoryStats(year: Int, month: Int): List<ExpertCategoryStat>
    
    /**
     * 전체 기록 수
     */
    @Query("SELECT COUNT(*) FROM recycling_records")
    suspend fun getTotalCount(): Int
    
    /**
     * 특정 기간 기록 수
     */
    @Query("""
        SELECT COUNT(*) FROM recycling_records 
        WHERE timestamp BETWEEN :startTime AND :endTime
    """)
    suspend fun getCountByPeriod(startTime: Long, endTime: Long): Int
    
    /**
     * 모든 기록 삭제
     */
    @Query("DELETE FROM recycling_records")
    suspend fun deleteAll()
    
    /**
     * 특정 기록 삭제
     */
    @Delete
    suspend fun delete(record: RecyclingRecord)
}

/**
 * 일반 모드 카테고리 통계
 */
data class CategoryStat(
    val categoryGeneral: String,
    val count: Int
)

/**
 * 전문가 모드 카테고리 통계
 */
data class ExpertCategoryStat(
    val categoryExpert: String?,
    val count: Int
)
