package com.facultyms.mobile.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.ActivityMainBinding
import com.facultyms.mobile.ui.apply.ApplyLeaveFragment
import com.facultyms.mobile.ui.auth.AuthActivity
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.dashboard.DashboardFragment
import com.facultyms.mobile.ui.leaves.MyLeavesFragment
import com.facultyms.mobile.ui.profile.ProfileFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        AppViewModelFactory(applicationContext.appContainer().repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        applyToolbarInsets()

        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> loadFragment(DashboardFragment())
                R.id.nav_my_leaves -> loadFragment(MyLeavesFragment())
                R.id.nav_apply -> loadFragment(ApplyLeaveFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
                else -> false
            }
        }

        observeState()
        viewModel.loadUser()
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

    private fun loadFragment(fragment: Fragment): Boolean {
        binding.toolbar.visibility = if (fragment is DashboardFragment) View.GONE else View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
        return true
    }

    fun openProfileFromDashboard() {
        binding.bottomNavigation.selectedItemId = R.id.nav_profile
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.loggedOut) {
                        startActivity(
                            Intent(this@MainActivity, AuthActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                        )
                        finish()
                        return@collect
                    }

                    state.user?.let {
                        binding.toolbar.subtitle = it.fullName
                    }

                    state.error?.let {
                        Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                        if (state.user == null) {
                            startActivity(
                                Intent(this@MainActivity, AuthActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                            )
                            finish()
                        }
                    }
                }
            }
        }
    }
}
