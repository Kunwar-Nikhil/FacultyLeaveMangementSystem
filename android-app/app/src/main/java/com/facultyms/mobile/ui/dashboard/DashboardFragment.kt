package com.facultyms.mobile.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.R
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.main.MainActivity
import com.facultyms.mobile.ui.main.MainViewModel

class DashboardFragment : Fragment() {
    private val viewModel: DashboardViewModel by viewModels {
        AppViewModelFactory(requireContext().appContainer().repository)
    }

    private val mainViewModel: MainViewModel by activityViewModels {
        AppViewModelFactory(requireContext().appContainer().repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
                val dashboardState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(mainState.isAdmin, mainState.user?.id) {
                    viewModel.refresh(mainState.isAdmin)
                }

                RoleBasedDashboardScreen(
                    user = mainState.user,
                    isAdmin = mainState.isAdmin,
                    uiState = dashboardState,
                    onRefresh = { viewModel.refresh(mainState.isAdmin) },
                    onApproveLeave = { leaveId -> viewModel.updateLeaveStatus(leaveId, "approved") },
                    onRejectLeave = { leaveId -> viewModel.updateLeaveStatus(leaveId, "rejected") },
                    onForwardToDean = { leaveId -> viewModel.updateLeaveStatus(leaveId, "approved") },
                    onMarkNotificationShown = viewModel::markNotificationShown,
                    onOpenProfile = { openProfileTab() },
                    onConsumedMessages = viewModel::clearMessages,
                )
            }
        }
    }

    private fun openProfileTab() {
        (activity as? MainActivity)?.openProfileFromDashboard() ?: run {
            activity
                ?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                ?.let { nav -> nav.selectedItemId = R.id.nav_profile }
        }
    }
}
