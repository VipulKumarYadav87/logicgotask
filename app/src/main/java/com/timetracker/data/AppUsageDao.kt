package com.timetracker.data

import androidx.room.*

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage")
    suspend fun getAllUsage(): List<AppUsageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(usage: List<AppUsageEntity>)

    @Query("DELETE FROM app_usage")
    suspend fun deleteAll()
}
