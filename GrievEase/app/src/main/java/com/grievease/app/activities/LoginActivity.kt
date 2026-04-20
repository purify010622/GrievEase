package com.grievease.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.TranslateAnimation
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.airbnb.lottie.LottieAnimationView
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.databinding.ActivityLoginBinding
import com.grievease.app.models.UserRole
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.LoginViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

/**
 * STEP 4 — LoginActivity wired to LoginViewModel via Retrofit.
 * - Calls real API (POST /auth/login)
 * - Navigates to OtpActivity passing universityId + masked email from server response
 * - Falls back gracefully if server is unreachable (shows error Snackbar)
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var selectedRole = UserRole.STUDENT

    // Lazily obtain ViewModel via the application-level factory
    private val viewModel: LoginViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    // Lottie URLs for each role
    private val lottieUrls = mapOf(
        UserRole.STUDENT to "https://lottie.host/a84db9de-0b2f-4d0e-b0b2-7f6d0e97cb97/JfPqS1o4wH.json",
        UserRole.FACULTY to "https://lottie.host/5403fd46-8e4a-4e9f-8a4a-6d8db26ab31d/gDhfGRVwIL.json",
        UserRole.ADMIN   to "https://lottie.host/c2e5071f-8de2-4c4e-a16a-8f1c63b0e0fa/sBGLFzHJze.json"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRoleSelector()
        setupSignIn()
        setupKeyboardListener()
        observeLoginState()
    }

    private fun setupRoleSelector() {
        binding.chipGroupRole.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            selectedRole = when (checkedIds.first()) {
                R.id.chipStudent -> UserRole.STUDENT
                R.id.chipFaculty -> UserRole.FACULTY
                R.id.chipAdmin   -> UserRole.ADMIN
                else             -> UserRole.STUDENT
            }
            binding.lottieRole.animate().alpha(0f).setDuration(150).withEndAction {
                // Remote Lottie URLs are currently failing with 403 Forbidden.
                // Using local placeholder from XML instead.
                binding.lottieRole.animate().alpha(1f).setDuration(200).start()
            }.start()
            binding.tilId.hint = when (selectedRole) {
                UserRole.STUDENT -> "University ID (e.g. STU001)"
                UserRole.FACULTY -> "Employee ID (e.g. FAC001)"
                UserRole.ADMIN   -> "Admin ID (e.g. ADM001)"
            }
        }
    }

    private fun setupSignIn() {
        binding.btnSignIn.setOnClickListener {
            AnimUtils.buttonPress(it)
            val id       = binding.etId.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (id.isEmpty()) {
                binding.tilId.error = "Please enter your ID"
                shakeField(binding.tilId); return@setOnClickListener
            }
            binding.tilId.error = null

            if (password.isEmpty()) {
                binding.tilPassword.error = "Please enter your password"
                shakeField(binding.tilPassword); return@setOnClickListener
            }
            binding.tilPassword.error = null

            // Map UserRole enum → API string expected by backend
            val roleString = selectedRole.name.lowercase()
            viewModel.login(id, password, roleString)
        }
    }

    private fun observeLoginState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.loadingOverlay.visibility = View.VISIBLE
                            binding.btnSignIn.isEnabled = false
                        }
                        is UiState.Success -> {
                            binding.loadingOverlay.visibility = View.GONE
                            binding.btnSignIn.isEnabled = true
                            // Move to OTP screen — pass universityId and masked email from server response
                            val data = state.data
                            val intent = Intent(this@LoginActivity, OtpActivity::class.java).apply {
                                putExtra("university_id",  data.universityId)
                                putExtra("masked_email",   data.maskedEmail)
                                putExtra("user_role",      selectedRole.name.lowercase())
                            }
                            startActivity(intent)
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                        }
                        is UiState.Error -> {
                            binding.loadingOverlay.visibility = View.GONE
                            binding.btnSignIn.isEnabled = true
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger))
                                .show()
                        }
                        is UiState.Unauthorized -> {
                            binding.loadingOverlay.visibility = View.GONE
                            binding.btnSignIn.isEnabled = true
                            Snackbar.make(binding.root, "Invalid credentials", Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger))
                                .show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun shakeField(view: View) {
        val shake = TranslateAnimation(-12f, 12f, 0f, 0f)
        shake.duration = 80; shake.repeatCount = 5
        shake.repeatMode = TranslateAnimation.REVERSE
        view.startAnimation(shake)
    }

    private fun setupKeyboardListener() {
        val rootView = binding.root
        rootView.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            private var wasKeyboardShown = false
            override fun onGlobalLayout() {
                val rect = android.graphics.Rect()
                rootView.getWindowVisibleDisplayFrame(rect)
                val screenHeight = rootView.rootView.height
                val keypadHeight = screenHeight - rect.bottom
                if (keypadHeight > screenHeight * 0.15) {
                    if (!wasKeyboardShown) {
                        wasKeyboardShown = true
                        binding.blobSection.animate().translationY(-80f).scaleX(0.85f).scaleY(0.85f).setDuration(300).start()
                    }
                } else {
                    if (wasKeyboardShown) {
                        wasKeyboardShown = false
                        binding.blobSection.animate().translationY(0f).scaleX(1f).scaleY(1f).setDuration(300).start()
                    }
                }
            }
        })
    }
}
