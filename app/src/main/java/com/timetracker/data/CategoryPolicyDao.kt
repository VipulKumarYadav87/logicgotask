package com.timetracker.data

import androidx.room.*

@Dao
interface CategoryPolicyDao {
    @Query("SELECT * FROM category_policy")
    suspend fun getAllPolicies(): List<CategoryPolicyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(policies: List<CategoryPolicyEntity>)
}
