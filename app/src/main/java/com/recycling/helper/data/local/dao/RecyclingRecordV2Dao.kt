package com.recycling.helper.data.local.dao

import androidx.room.*
import com.recycling.helper.data.local.entity.RecyclingRecordV2
import com.recycling.helper.data.local.entity.DetectionSession

/**
 * RecyclingRecordV2 DAO
 * 
 * 다중 객체 탐지 결과 접근
 */
@Dao
interface RecyclingRecordV2Dao {
    
    // ========================================
    // 기본 CRUD
    // ========================================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecyclingRecordV2): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<RecyclingRecordV2>)
    
    @Query("SELECT * FROM recycling_records_v2 ORDER BY timestamp DESC")
    fun getAllRecords(): kotlinx.coroutines.flow.Flow<List<RecyclingRecordV2>>
    
    @Query("DELETE FROM recycling_records_v2")
    suspend fun deleteAll()
    
    // ========================================
    // 세션 관련
    // ========================================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: DetectionSession): Long
    
    @Query("SELECT * FROM detection_sessions WHERE sessionId = :sessionId")
    suspend fun getSession(sessionId: String): DetectionSession?
    
    @Query("SELECT * FROM recycling_records_v2 WHERE sessionId = :sessionId")
    suspend fun getRecordsBySession(sessionId: String): List<RecyclingRecordV2>
    
    // ========================================
    // 주간/월간 통계
    // ========================================
    
    @Query("""
        SELECT * FROM recycling_records_v2 
        WHERE weekOfYear = :week AND year = :year
        ORDER BY timestamp DESC
    """)
    suspend fun getWeeklyRecords(week: Int, year: Int): List<RecyclingRecordV2>
    
    @Query("""
        SELECT * FROM recycling_records_v2 
        WHERE month = :month AND year = :year
        ORDER BY timestamp DESC
    """)
    suspend fun getMonthlyRecords(month: Int, year: Int): List<RecyclingRecordV2>
    
    // ========================================
    // 카테고리별 통계
    // ========================================
    
    @Query("""
        SELECT * FROM recycling_records_v2 
        WHERE itemName = :category
        ORDER BY timestamp DESC
    """)
    suspend fun getRecordsByCategory(category: String): List<RecyclingRecordV2>
    
    @Query("""
        SELECT COUNT(*) FROM recycling_records_v2 
        WHERE itemName = :category
    """)
    suspend fun getCategoryCount(category: String): Int
    
    // ========================================
    // 날짜별 통계
    // ========================================
    
    @Query("""
        SELECT * FROM recycling_records_v2 
        WHERE date(timestamp / 1000, 'unixepoch') = :date
        ORDER BY timestamp DESC
    """)
    suspend fun getRecordsByDate(date: String): List<RecyclingRecordV2>
}
