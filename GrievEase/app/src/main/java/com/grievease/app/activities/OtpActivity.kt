package com.grievease.app.activities

import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.databinding.ActivityOtpBinding
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.AppNavigator
import com.grievease.app.viewmodels.LoginViewModel
import com.grievease.app.viewmodels.UiState
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

/**
 * STEP 4 — OtpActivity wired to LoginViewModel.verifyOtp()
 * On success: FCM token is registered, then navigates to appropriate MainActivity.
 */
class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private lateinit var otpBoxes: List<EditText>
    private var countdownTimer: CountDownTimer? = null

    private lateinit var universityId: String
    private lateinit var userRole: String

    private val viewModel: LoginViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        universityId = intent.getStringExtra("university_id") ?: ""
        userRole     = intent.getStringExtra("user_role") ?: "student"

        otpBoxes = listOf(
            binding.otp1, binding.otp2, binding.otp3,
            binding.otp4, binding.otp5, binding.otp6
        )

        // Display masked contact
        val maskedEmail = intent.getStringExtra("masked_email") ?: ""
        binding.tvMaskedContact.text = maskedEmail

        setupOtpInputs()
        setupBackButton()
        setupVerifyButton()
        setupResend()
        startCountdown()
        observeOtpState()
        observeResendState()

        binding.otp1.requestFocus()
    }

    private fun setupOtpInputs() {
        otpBoxes.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1) {
                        if (index < otpBoxes.size - 1) otpBoxes[index + 1].requestFocus()
                        editText.setBackgroundResource(R.drawable.bg_otp_box_focused)
                        if (index == otpBoxes.size - 1) {
                            val otp = otpBoxes.joinToString("") { it.text.toString() }
                            if (otp.length == 6) submitOtp(otp)
                        }
                    } else if (s?.length == 0) {
                        editText.setBackgroundResource(R.drawable.bg_otp_box)
                    }
                }
            })
            editText.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (editText.text.isEmpty() && index > 0) {
                        otpBoxes[index - 1].apply { requestFocus(); setText(""); setBackgroundResource(R.drawable.bg_otp_box) }
                        return@setOnKeyListener true
                    }
                }
                false
            }
            editText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus && editText.text.isEmpty()) editText.setBackgroundResource(R.drawable.bg_otp_box_focused)
                else if (!hasFocus && editText.text.isEmpty()) editText.setBackgroundResource(R.drawable.bg_otp_box)
            }
        }
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun setupVerifyButton() {
        binding.btnVerify.setOnClickListener {
            AnimUtils.buttonPress(it)
            val otp = otpBoxes.joinToString("") { it.text.toString() }
            if (otp.length < 6) {
                Snackbar.make(binding.root, "Please enter complete OTP", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            submitOtp(otp)
        }
    }

    private fun submitOtp(otp: String) {
        binding.btnVerify.isEnabled = false
        viewModel.verifyOtp(universityId, otp)
    }

    private fun observeOtpState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.otpState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.btnVerify.isEnabled = false
                            otpBoxes.forEach { it.setBackgroundResource(R.drawable.bg_otp_box_focused) }
                        }
                        is UiState.Success -> {
                            // Animate success boxes
                            otpBoxes.forEachIndexed { i, et ->
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    et.setBackgroundResource(R.drawable.bg_otp_box_success)
                                    AnimUtils.scaleIn(et, duration = 150)
                                }, i * 80L)
                            }

                            // Register FCM token with backend
                            FirebaseMessaging.getInstance().token.addOnSuccessListener { fcmToken ->
                                lifecycleScope.launch {
                                    val authRepo = com.grievease.app.repository.AuthRepository(
                                        (application as GrievEaseApp).let {
                                            com.grievease.app.network.RetrofitClient.apiService
                                        },
                                        (application as GrievEaseApp).tokenManager
                                    )
                                    authRepo.registerFcmToken(fcmToken)
                                }
                            }

                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                AppNavigator.navigateToMain(this@OtpActivity)
                                finish()
                            }, 800)
                        }
                        is UiState.Error -> {
                            binding.btnVerify.isEnabled = true
                            otpBoxes.forEach { et ->
                                et.setBackgroundResource(R.drawable.bg_otp_box_error)
                                AnimUtils.shakeView(et)
                            }
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                otpBoxes.forEach { et ->
                                    et.setBackgroundResource(R.drawable.bg_otp_box)
                                    et.setText("")
                                }
                                binding.otp1.requestFocus()
                            }, 800)
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun observeResendState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.resendState.collect { state ->
                    if (state is UiState.Success) {
                        Snackbar.make(binding.root, getString(R.string.otp_sent), Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(getColor(R.color.success)).show()
                    } else if (state is UiState.Error) {
                        Snackbar.make(binding.root, state.message, Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(getColor(R.color.danger)).show()
                    }
                }
            }
        }
    }

    private fun setupResend() {
        binding.tvResend.setOnClickListener {
            if (binding.tvResend.isEnabled) {
                binding.tvResend.isEnabled = false
                startCountdown()
                otpBoxes.forEach { it.setText(""); it.setBackgroundResource(R.drawable.bg_otp_box) }
                binding.otp1.requestFocus()
                viewModel.resendOtp(universityId)
            }
        }
    }

    private fun startCountdown() {
        countdownTimer?.cancel()
        binding.tvResend.isEnabled = false
        binding.tvResend.setTextColor(getColor(R.color.text_secondary))
        binding.tvCountdown.visibility = View.VISIBLE

        countdownTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(msLeft: Long) {
                binding.tvCountdown.text = String.format("Resend in 0:%02d", msLeft / 1000)
            }
            override fun onFinish() {
                binding.tvResend.isEnabled = true
                binding.tvResend.setTextColor(getColor(R.color.primary))
                binding.tvCountdown.visibility = View.GONE
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countdownTimer?.cancel()
    }
}
