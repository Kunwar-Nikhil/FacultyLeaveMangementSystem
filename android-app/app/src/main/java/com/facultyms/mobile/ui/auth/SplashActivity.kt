package com.facultyms.mobile.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.facultyms.mobile.R
import androidx.lifecycle.lifecycleScope
import com.facultyms.mobile.core.appContainer
import com.facultyms.mobile.databinding.ActivitySplashBinding
import com.facultyms.mobile.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySafeAreaInsets()

        lifecycleScope.launch {
            delay(600)
            val repository = applicationContext.appContainer().repository
            val destination = if (repository.getCachedSession() != null) {
                when (repository.restoreSession()) {
                    is com.facultyms.mobile.core.AppResult.Success -> MainActivity::class.java
                    else -> AuthActivity::class.java
                }
            } else {
                AuthActivity::class.java
            }
            startActivity(Intent(this@SplashActivity, destination))
            finish()
        }
    }

    private fun applySafeAreaInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val topPadding = statusBarInset + resources.getDimensionPixelSize(R.dimen.space_12)
            view.updatePadding(top = topPadding)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }
}
