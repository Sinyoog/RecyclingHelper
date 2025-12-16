// app/src/main/java/com/recycling/helper/data/local/RecyclingDatabase.kt
// Room 데이터베이스 정의

package com.recycling.helper.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.recycling.helper.data.local.dao.RecyclingRecordDao
import com.recycling.helper.data.local.dao.RecyclingRecordV2Dao
import com.recycling.helper.data.local.dao.SearchHistoryDao
import com.recycling.helper.data.local.entity.RecyclingRecord
import com.recycling.helper.data.local.entity.SearchHistory
import com.recycling.helper.data.local.entity.RecyclingRecordV2
import com.recycling.helper.data.local.entity.DetectionSession

@Database(
    entities = [
        RecyclingRecord::class, 
        SearchHistory::class,
        RecyclingRecordV2::class,
        DetectionSession::class
    ],
    version = 3,  // 버전 업!
    exportSchema = false
)
abstract class RecyclingDatabase : RoomDatabase() {
    
    abstract fun recyclingRecordDao(): RecyclingRecordDao
    abstract fun recyclingRecordV2Dao(): RecyclingRecordV2Dao
    abstract fun searchHistoryDao(): SearchHistoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: RecyclingDatabase? = null
        
        fun getDatabase(context: Context): RecyclingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecyclingDatabase::class.java,
                    "recycling_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
