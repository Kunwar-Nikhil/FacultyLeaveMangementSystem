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
import com.facultyms.mobile.data.remote.dto.SignupRequest
import com.facultyms.mobile.databinding.ActivitySignupBinding
import com.facultyms.mobile.ui.common.AppViewModelFactory
import com.facultyms.mobile.ui.main.MainActivity
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding

    private val viewModel: AuthViewModel by viewModels {
        AppViewModelFactory(applicationContext.appContainer().repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySafeAreaInsets()

        binding.btnSignup.setOnClickListener {
            val request = buildRequest() ?: return@setOnClickListener
            viewModel.signup(request)
        }

        observeState()
    }

    private fun applySafeAreaInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navigationInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            binding.signupHeader.updatePadding(
                top = statusBarInset + resources.getDimensionPixelSize(R.dimen.space_16),
            )
            view.updatePadding(bottom = navigationInset + resources.getDimensionPixelSize(R.dimen.space_16))
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.visibility = if (state.loading) View.VISIBLE else View.GONE
                    binding.btnSignup.isEnabled = !state.loading
                    binding.etFullName.isEnabled = !state.loading
                    binding.etEmail.isEnabled = !state.loading
                    binding.etPhone.isEnabled = !state.loading
                    binding.etAge.isEnabled = !state.loading
                    binding.spGender.isEnabled = !state.loading
                    binding.spDepartment.isEnabled = !state.loading
                    binding.etSubjects.isEnabled = !state.loading
                    binding.etPassword.isEnabled = !state.loading
                    binding.etPhotoUrl.isEnabled = !state.loading

                    state.error?.let {
                        Toast.makeText(this@SignupActivity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }

                    if (state.success) {
                        startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                        finishAffinity()
                    }
                }
            }
        }
    }

    private fun buildRequest(): SignupRequest? {
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        val ageString = binding.etAge.text?.toString()?.trim().orEmpty()
        val gender = binding.spGender.selectedItem?.toString().orEmpty()
        val department = binding.spDepartment.selectedItem?.toString().orEmpty()
        val subjects = binding.etSubjects.text?.toString()?.split(",")
            ?.map { it.trim().lowercase() }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val photoUrl = binding.etPhotoUrl.text?.toString()?.trim().orEmpty()

        if (fullName.length < 3) {
            toast("Full name should be at least 3 characters")
            return null
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Enter a valid email")
            return null
        }
        if (!phone.matches(Regex("^[6-9]\\d{9}$"))) {
            toast("Phone number must be a valid 10-digit Indian mobile")
            return null
        }

        val age = ageString.toIntOrNull()
        if (age == null || age !in 18..100) {
            toast("Age must be between 18 and 100")
            return null
        }

        if (subjects.isEmpty()) {
            toast("Enter at least one subject")
            return null
        }

        if (!isStrongPassword(password)) {
            toast("Password must include upper, lower, number and symbol")
            return null
        }

        return SignupRequest(
            fullName = fullName,
            email = email,
            phoneNo = phone,
            age = age,
            gender = gender,
            department = department,
            subjects = subjects,
            password = password,
            photoUrl = photoUrl.ifBlank { null },
        )
    }

    private fun isStrongPassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }
        return hasUpper && hasLower && hasDigit && hasSpecial
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
