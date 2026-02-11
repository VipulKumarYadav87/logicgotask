package com.timetracker.domain.model

data class AppUsage(
    val packageName: String,
    val appName: String,
    val category: Category,
    val totalUsageTime: Long
)
