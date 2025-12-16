// app/src/main/java/com/recycling/helper/data/local/entity/SearchHistory.kt
// 검색 기록 Entity

package com.recycling.helper.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class SearchHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val query: String,
    val timestamp: Long
)
