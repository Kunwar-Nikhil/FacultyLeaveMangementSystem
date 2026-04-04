package com.facultyms.mobile.ui.leaves

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.FragmentMyLeavesBinding
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.common.adapters.LeaveAdapter
import kotlinx.coroutines.launch

class MyLeavesFragment : Fragment() {
    private var _binding: FragmentMyLeavesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MyLeavesViewModel by viewModels {
        AppViewModelFactory(requireContext().appContainer().repository)
    }

    private val adapter = LeaveAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentMyLeavesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.swipeRefresh.setColorSchemeResources(R.color.primary, R.color.primary_variant)
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.surface)
        binding.rvLeaves.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLeaves.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }

        observeState()
        viewModel.refresh()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.swipeRefresh.isRefreshing = state.loading
                    adapter.submitList(state.leaves)
                    binding.tvEmpty.visibility = if (state.leaves.isEmpty()) View.VISIBLE else View.GONE

                    state.error?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
