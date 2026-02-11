package com.timetracker.data

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.*

class UsageRepository(private val context: Context, private val appUsageDao: AppUsageDao, private val categoryPolicyDao: CategoryPolicyDao) {

    suspend fun refreshUsageStats() {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
        
        val entities = usageStats.map { stats ->
            val packageName = stats.packageName
            val appName = context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(packageName, 0)).toString()
            val category = getCategoryForPackage(packageName)
            AppUsageEntity(packageName, appName, category, stats.totalTimeInForeground / 1000 / 60)
        }

        appUsageDao.deleteAll()
        appUsageDao.insertAll(entities)
    }

    suspend fun getAllUsage() = appUsageDao.getAllUsage()
    
    suspend fun getAllPolicies() = categoryPolicyDao.getAllPolicies()
    
    suspend fun savePolicies(policies: List<CategoryPolicyEntity>) = categoryPolicyDao.insertAll(policies)

    private fun getCategoryForPackage(packageName: String): String {
        return when {
            packageName.contains("instagram") || packageName.contains("facebook") || packageName.contains("snapchat") -> "Social Media"
            packageName.contains("youtube") || packageName.contains("netflix") || packageName.contains("hotstar") -> "Entertainment"
            packageName.contains("classroom") || packageName.contains("khanacademy") -> "Education"
            else -> "Other"
        }
    }
}
