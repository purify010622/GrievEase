package com.grievease.app.activities

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.grievease.app.databinding.ActivitySplashBinding
import com.airbnb.lottie.LottieAnimationView
import com.grievease.app.utils.AppNavigator

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Full screen immersive
        makeFullScreen()

        // Start gradient animation
        animateGradient()

        // Start animation sequence
        startAnimationSequence()
    }

    private fun makeFullScreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = android.graphics.Color.TRANSPARENT
            navigationBarColor = android.graphics.Color.TRANSPARENT
        }
        WindowInsetsControllerCompat(window, binding.root).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun animateGradient() {
        val gradientDrawable = binding.rootLayout.background as? GradientDrawable
        if (gradientDrawable != null) {
            val animator = ValueAnimator.ofFloat(0f, 360f)
            animator.duration = 3000
            animator.repeatCount = ValueAnimator.INFINITE
            animator.addUpdateListener { animation ->
                val angle = animation.animatedValue as Float
                gradientDrawable.orientation = when {
                    angle < 90 -> GradientDrawable.Orientation.TL_BR
                    angle < 180 -> GradientDrawable.Orientation.TR_BL
                    angle < 270 -> GradientDrawable.Orientation.BR_TL
                    else -> GradientDrawable.Orientation.BL_TR
                }
            }
            animator.start()
        }
    }

    private fun startAnimationSequence() {
        // 300ms: Lottie plays
        handler.postDelayed({
            binding.lottieAnimation.playAnimation()
        }, 300)

        // 800ms: Title slides up + fades in
        handler.postDelayed({
            binding.tvTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setInterpolator(DecelerateInterpolator())
                .start()
            binding.tvTitle.translationY = 40f
            binding.tvTitle.alpha = 0f
            binding.tvTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 800)

        // 1100ms: Subtitle slides up + fades in
        handler.postDelayed({
            binding.tvSubtitle.translationY = 40f
            binding.tvSubtitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 1100)

        // 1500ms: Progress indicator fades in
        handler.postDelayed({
            binding.progressIndicator.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        }, 1500)

        // 3000ms: Navigate to LoginActivity or Main (if logged in)
        handler.postDelayed({
            navigateNext()
        }, 3000)
    }

    private fun navigateNext() {
        if (AppNavigator.isLoggedIn(this)) {
            AppNavigator.navigateToMain(this)
        } else {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
