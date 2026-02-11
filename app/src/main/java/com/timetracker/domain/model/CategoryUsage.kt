package com.timetracker.domain.model

data class CategoryUsage(
    val category: Category,
    val usedTimeInMinutes: Int,
    val limitInMinutes: Int
)
