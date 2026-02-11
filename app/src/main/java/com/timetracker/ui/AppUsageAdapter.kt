package com.timetracker.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.timetracker.R
import com.timetracker.data.AppUsageEntity

class AppUsageAdapter(private val appUsages: List<AppUsageEntity>) : RecyclerView.Adapter<AppUsageAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val appName: TextView = view.findViewById(R.id.textViewAppName)
        val appUsage: TextView = view.findViewById(R.id.textViewAppUsage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_usage, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appUsage = appUsages[position]
        holder.appName.text = appUsage.appName
        holder.appUsage.text = "${appUsage.totalUsageTime} min"
    }

    override fun getItemCount() = appUsages.size
}
