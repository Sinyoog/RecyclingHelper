// app/src/main/java/com/recycling/helper/data/local/dao/SearchHistoryDao.kt
// 검색 기록 DAO

package com.recycling.helper.data.local.dao

import androidx.room.*
import com.recycling.helper.data.local.entity.SearchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {
    
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearches(limit: Int = 3): Flow<List<SearchHistory>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: SearchHistory)
    
    @Delete
    suspend fun deleteSearch(search: SearchHistory)
    
    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}
