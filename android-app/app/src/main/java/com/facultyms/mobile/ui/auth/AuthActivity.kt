package com.facultyms.mobile.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.facultyms.mobile.R
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.ActivityAuthBinding
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.main.MainActivity
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding

    private val viewModel: AuthViewModel by viewModels {
        AppViewModelFactory(applicationContext.appContainer().repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySafeAreaInsets()

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            if (!isValid(email, password)) return@setOnClickListener

            viewModel.login(email, password, binding.cbAdmin.isChecked)
        }

        binding.btnGoSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        observeState()
    }

    private fun applySafeAreaInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val vertical = resources.getDimensionPixelSize(R.dimen.space_20)
            view.updatePadding(top = statusBarInset + vertical)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.visibility = if (state.loading) View.VISIBLE else View.GONE
                    binding.btnLogin.isEnabled = !state.loading
                    binding.btnGoSignup.isEnabled = !state.loading
                    binding.etEmail.isEnabled = !state.loading
                    binding.etPassword.isEnabled = !state.loading
                    binding.cbAdmin.isEnabled = !state.loading

                    state.error?.let {
                        Toast.makeText(this@AuthActivity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }

                    if (state.success) {
                        startActivity(Intent(this@AuthActivity, MainActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }

    private fun isValid(email: String, password: String): Boolean {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.length < 8) {
            Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT)
                .show()
            return false
        }
        return true
    }
}
