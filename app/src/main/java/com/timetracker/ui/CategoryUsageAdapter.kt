package com.timetracker.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.timetracker.R
import com.timetracker.domain.model.CategoryUsage

class CategoryUsageAdapter(
    private val categoryUsages: List<CategoryUsage>,
    private val onViewDetails: (CategoryUsage) -> Unit,
    private val onManageLimits: (CategoryUsage) -> Unit
) : RecyclerView.Adapter<CategoryUsageAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryName: TextView = view.findViewById(R.id.textViewCategoryName)
        val usageTime: TextView = view.findViewById(R.id.textViewUsageTime)
        val remainingTime: TextView = view.findViewById(R.id.textViewRemainingTime)
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
        val buttonViewDetails: Button = view.findViewById(R.id.buttonViewDetails)
        val buttonManageLimits: Button = view.findViewById(R.id.buttonManageLimits)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_usage, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val categoryUsage = categoryUsages[position]
        holder.categoryName.text = categoryUsage.category.name
        holder.usageTime.text = "Used: ${categoryUsage.usedTimeInMinutes} min"
        val remaining = (categoryUsage.limitInMinutes - categoryUsage.usedTimeInMinutes).coerceAtLeast(0)
        holder.remainingTime.text = "Remaining: $remaining min"
        holder.progressBar.max = categoryUsage.limitInMinutes
        holder.progressBar.progress = categoryUsage.usedTimeInMinutes

        holder.buttonViewDetails.setOnClickListener { onViewDetails(categoryUsage) }
        holder.buttonManageLimits.setOnClickListener { onManageLimits(categoryUsage) }
    }

    override fun getItemCount() = categoryUsages.size
}
