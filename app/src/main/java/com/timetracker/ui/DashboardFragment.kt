package com.timetracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.timetracker.R
import com.timetracker.ads.AdsManager
import com.timetracker.data.AppDatabase
import com.timetracker.data.UsageRepository
import com.timetracker.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UsageViewModel by viewModels {
        UsageViewModelFactory(UsageRepository(requireContext(), AppDatabase.getDatabase(requireContext()).appUsageDao(), AppDatabase.getDatabase(requireContext()).categoryPolicyDao()))
    }

    private lateinit var adsManager: AdsManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adsManager = AdsManager(requireContext())

        binding.recyclerViewCategories.layoutManager = LinearLayoutManager(requireContext())

        viewModel.categoryUsages.observe(viewLifecycleOwner) { usages ->
            binding.recyclerViewCategories.adapter = CategoryUsageAdapter(
                usages,
                onViewDetails = { categoryUsage ->
                    val action = DashboardFragmentDirections.actionDashboardFragmentToCategoryDetailFragment(categoryUsage.category.name)
                    findNavController().navigate(action)
                },
                onManageLimits = {
                    findNavController().navigate(R.id.action_dashboardFragment_to_settingsFragment)
                }
            )
        }

        viewModel.loadUsageData()

        adsManager.loadBannerAd(binding.bannerAdContainer)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
