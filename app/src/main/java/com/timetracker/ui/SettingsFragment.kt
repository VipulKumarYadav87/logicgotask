package com.timetracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.timetracker.data.AppDatabase
import com.timetracker.data.UsageRepository
import com.timetracker.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UsageViewModel by viewModels {
        UsageViewModelFactory(UsageRepository(requireContext(), AppDatabase.getDatabase(requireContext()).appUsageDao(), AppDatabase.getDatabase(requireContext()).categoryPolicyDao()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerViewSettings.layoutManager = LinearLayoutManager(requireContext())

        viewModel.categoryUsages.observe(viewLifecycleOwner) { usages ->
            binding.recyclerViewSettings.adapter = SettingsAdapter(usages) { category, newLimit ->
                viewModel.updatePolicy(category, newLimit)
            }
        }

        viewModel.loadUsageData()

        binding.buttonSaveChanges.setOnClickListener {
            // Policies are updated on the fly in this implementation, but we could add a "Save" button logic here.
            requireActivity().onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
