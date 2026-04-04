package com.facultyms.mobile.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.ActivityAdminApprovalsBinding
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.common.adapters.AdminLeaveAdapter
import kotlinx.coroutines.launch

class AdminApprovalsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminApprovalsBinding

    private val viewModel: AdminViewModel by viewModels {
        AppViewModelFactory(applicationContext.appContainer().repository)
    }

    private val adapter = AdminLeaveAdapter { leave, action ->
        viewModel.updateStatus(leave.id, action)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminApprovalsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        applyToolbarInsets()
        binding.toolbar.setNavigationOnClickListener { finish() }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.rvAdminLeaves.layoutManager = LinearLayoutManager(this)
        binding.rvAdminLeaves.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }

        observeState()
        viewModel.refresh()
    }

    private fun applyToolbarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { view, insets ->
            val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val horizontal = resources.getDimensionPixelSize(R.dimen.space_16)
            val vertical = resources.getDimensionPixelSize(R.dimen.space_8)
            view.updatePadding(
                left = horizontal,
                right = horizontal,
                top = statusBarInset + vertical,
                bottom = vertical,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.toolbar)
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.swipeRefresh.isRefreshing = state.loading
                    adapter.submitList(state.leaves)
                    binding.tvEmpty.visibility = if (state.leaves.isEmpty()) View.VISIBLE else View.GONE

                    state.error?.let {
                        Toast.makeText(this@AdminApprovalsActivity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearMessage()
                    }

                    state.actionMessage?.let {
                        Toast.makeText(this@AdminApprovalsActivity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearMessage()
                    }
                }
            }
        }
    }
}
