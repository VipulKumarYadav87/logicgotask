package com.timetracker.ui

import androidx.lifecycle.*
import com.timetracker.data.CategoryPolicyEntity
import com.timetracker.data.UsageRepository
import com.timetracker.domain.model.Category
import com.timetracker.domain.model.CategoryUsage
import kotlinx.coroutines.launch

class UsageViewModel(private val repository: UsageRepository) : ViewModel() {

    private val _categoryUsages = MutableLiveData<List<CategoryUsage>>()
    val categoryUsages: LiveData<List<CategoryUsage>> = _categoryUsages

    fun loadUsageData() {
        viewModelScope.launch {
            repository.refreshUsageStats()
            val usage = repository.getAllUsage()
            val policies = repository.getAllPolicies()

            val usages = Category.values().map { category ->
                val usedTime = usage.filter { it.category == category.name }.sumOf { it.totalUsageTime }.toInt()
                val policy = policies.find { it.category == category.name }
                val limit = policy?.dailyLimitMinutes ?: 60 // Default 60 mins
                CategoryUsage(category, usedTime, limit)
            }
            _categoryUsages.postValue(usages)
        }
    }

    fun updatePolicy(category: String, limitMinutes: Int) {
        viewModelScope.launch {
            repository.savePolicies(listOf(CategoryPolicyEntity(category, limitMinutes)))
            loadUsageData()
        }
    }
}

class UsageViewModelFactory(private val repository: UsageRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsageViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
