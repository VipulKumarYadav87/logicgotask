package com.timetracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.timetracker.data.AppDatabase
import com.timetracker.data.UsageRepository
import com.timetracker.databinding.FragmentCategoryDetailBinding
import kotlinx.coroutines.launch

class CategoryDetailFragment : Fragment() {

    private var _binding: FragmentCategoryDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categoryName = arguments?.getString("categoryName") ?: return

        binding.recyclerViewAppUsage.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            val repo = UsageRepository(requireContext(), AppDatabase.getDatabase(requireContext()).appUsageDao(), AppDatabase.getDatabase(requireContext()).categoryPolicyDao())
            val allUsage = repo.getAllUsage()
            val filtered = allUsage.filter { it.category == categoryName }.sortedByDescending { it.totalUsageTime }
            binding.recyclerViewAppUsage.adapter = AppUsageAdapter(filtered)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
