package com.timetracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<AppUsageEntity>)

    @Query("SELECT * FROM app_usage WHERE date = :date")
    fun getTodayUsage(date: String): Flow<List<AppUsageEntity>>

    @Query("DELETE FROM app_usage WHERE date != :today")
    suspend fun deleteOld(today: String)
}
