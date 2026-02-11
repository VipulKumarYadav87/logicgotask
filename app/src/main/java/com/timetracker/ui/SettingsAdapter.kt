package com.timetracker.ui

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.timetracker.R
import com.timetracker.domain.model.CategoryUsage

class SettingsAdapter(
    private val usages: List<CategoryUsage>,
    private val onLimitChanged: (String, Int) -> Unit
) : RecyclerView.Adapter<SettingsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryName: TextView = view.findViewById(R.id.textViewCategoryName)
        val editTextLimit: EditText = view.findViewById(R.id.editTextLimit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_setting, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val usage = usages[position]
        holder.categoryName.text = usage.category.name
        holder.editTextLimit.setText(usage.limitInMinutes.toString())

        holder.editTextLimit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val newLimit = s.toString().toIntOrNull() ?: 0
                onLimitChanged(usage.category.name, newLimit)
            }
        })
    }

    override fun getItemCount() = usages.size
}
