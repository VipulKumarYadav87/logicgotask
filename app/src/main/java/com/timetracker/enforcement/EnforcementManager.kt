package com.timetracker.enforcement

import android.content.Context
import com.timetracker.data.UsageRepository

class EnforcementManager(private val context: Context, private val repository: UsageRepository) {

    suspend fun checkAndEnforceLimits() {
        val policies = repository.getAllPolicies()
        val usage = repository.getAllUsage()

        for (policy in policies) {
            val categoryUsage = usage.filter { it.category == policy.category }.sumOf { it.totalUsageTime }
            if (categoryUsage >= policy.dailyLimitMinutes) {
                triggerEnforcement(policy.category)
            }
        }
    }

    private fun triggerEnforcement(category: String) {
        // For now, we'll just log a message. We'll implement the actual enforcement later.
        println("Limit reached for category: $category")
    }
}
