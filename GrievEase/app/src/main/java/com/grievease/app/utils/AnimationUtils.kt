package com.grievease.app.utils

import android.animation.*
import android.view.View
import android.view.ViewGroup
import android.view.animation.*
import androidx.interpolator.view.animation.FastOutSlowInInterpolator

/**
 * AnimationUtils - Centralized animation helpers matching the GrievEase design system.
 * All timings and interpolators follow the spec:
 * - Entry animations: 300ms, DecelerateInterpolator
 * - Card appears: 250ms, OvershootInterpolator
 * - Button press: spring physics (scale 0.95→1.02→1.0)
 */
object AnimUtils {

    // ============================================================
    // FADE ANIMATIONS
    // ============================================================

    fun fadeIn(view: View, duration: Long = 300, delay: Long = 0) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .alpha(1f)
            .setDuration(duration)
            .setStartDelay(delay)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    fun fadeOut(view: View, duration: Long = 300) {
        view.animate()
            .alpha(0f)
            .setDuration(duration)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction { view.visibility = View.GONE }
            .start()
    }

    // ============================================================
    // SLIDE ANIMATIONS
    // ============================================================

    fun slideUp(view: View, duration: Long = 300, delay: Long = 0, translationY: Float = 40f) {
        view.alpha = 0f
        view.translationY = translationY
        view.visibility = View.VISIBLE
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(duration)
            .setStartDelay(delay)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    fun slideDown(view: View, duration: Long = 300) {
        view.animate()
            .alpha(0f)
            .translationY(40f)
            .setDuration(duration)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction {
                view.visibility = View.GONE
                view.translationY = 0f
            }
            .start()
    }

    // ============================================================
    // SCALE ANIMATIONS
    // ============================================================

    fun scaleIn(view: View, duration: Long = 250, delay: Long = 0) {
        view.scaleX = 0.85f
        view.scaleY = 0.85f
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(duration)
            .setStartDelay(delay)
            .setInterpolator(OvershootInterpolator(1.5f))
            .start()
    }

    fun pulseAnimation(view: View, scaleTo: Float = 1.1f, duration: Long = 2000) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, scaleTo, 1f).apply { repeatCount = ValueAnimator.INFINITE }
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, scaleTo, 1f).apply { repeatCount = ValueAnimator.INFINITE }
        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY)
        set.duration = duration
        set.interpolator = AccelerateDecelerateInterpolator()
        set.start()
    }

    // ============================================================
    // BUTTON PRESS (Spring-like)
    // ============================================================

    fun buttonPress(view: View) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(80)
            .withEndAction {
                view.animate()
                    .scaleX(1.02f)
                    .scaleY(1.02f)
                    .setDuration(100)
                    .withEndAction {
                        view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(60)
                            .start()
                    }
                    .start()
            }
            .start()
    }

    // ============================================================
    // COUNTER ANIMATION (for stat cards)
    // ============================================================

    fun countUp(from: Int, to: Int, duration: Long = 800, onUpdate: (Int) -> Unit) {
        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = duration
        animator.interpolator = OvershootInterpolator(1.2f)
        animator.addUpdateListener { onUpdate(it.animatedValue as Int) }
        animator.start()
    }

    fun countUpFloat(from: Float, to: Float, duration: Long = 800, format: String = "%.1f", onUpdate: (String) -> Unit) {
        val animator = ValueAnimator.ofFloat(from, to)
        animator.duration = duration
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener {
            onUpdate(String.format(format, it.animatedValue as Float))
        }
        animator.start()
    }

    // ============================================================
    // SHAKE ANIMATION (for errors)
    // ============================================================

    fun shakeView(view: View) {
        val animation = TranslateAnimation(-12f, 12f, 0f, 0f)
        animation.duration = 80
        animation.repeatCount = 5
        animation.repeatMode = Animation.REVERSE
        animation.interpolator = LinearInterpolator()
        view.startAnimation(animation)
    }

    // ============================================================
    // STAGGERED ANIMATIONS
    // ============================================================

    fun staggeredSlideUp(views: List<View>, delayPerItem: Long = 80) {
        views.forEachIndexed { index, view ->
            slideUp(view, delay = index * delayPerItem)
        }
    }

    fun staggeredScaleIn(views: List<View>, delayPerItem: Long = 80) {
        views.forEachIndexed { index, view ->
            scaleIn(view, delay = index * delayPerItem)
        }
    }

    // ============================================================
    // EXPAND / COLLAPSE
    // ============================================================

    fun expand(view: View, duration: Long = 300) {
        view.measure(
            View.MeasureSpec.makeMeasureSpec((view.parent as View).width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val targetHeight = view.measuredHeight
        view.layoutParams.height = 0
        view.visibility = View.VISIBLE
        view.alpha = 0f

        val heightAnimator = ValueAnimator.ofInt(0, targetHeight)
        heightAnimator.duration = duration
        heightAnimator.interpolator = AccelerateDecelerateInterpolator()
        heightAnimator.addUpdateListener { animation ->
            view.layoutParams.height = animation.animatedValue as Int
            view.requestLayout()
        }

        val alphaAnimator = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
        alphaAnimator.duration = duration

        AnimatorSet().apply {
            playTogether(heightAnimator, alphaAnimator)
            start()
        }
    }

    fun collapse(view: View, duration: Long = 300) {
        val initialHeight = view.measuredHeight
        val heightAnimator = ValueAnimator.ofInt(initialHeight, 0)
        heightAnimator.duration = duration
        heightAnimator.interpolator = AccelerateDecelerateInterpolator()
        heightAnimator.addUpdateListener { animation ->
            view.layoutParams.height = animation.animatedValue as Int
            view.requestLayout()
        }
        heightAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.visibility = View.GONE
            }
        })

        val alphaAnimator = ObjectAnimator.ofFloat(view, "alpha", 1f, 0f)
        alphaAnimator.duration = duration

        AnimatorSet().apply {
            playTogether(heightAnimator, alphaAnimator)
            start()
        }
    }

    // ============================================================
    // CIRCULAR REVEAL (for page transitions)
    // ============================================================

    fun circularReveal(view: View, centerX: Int, centerY: Int) {
        val maxRadius = Math.hypot(view.width.toDouble(), view.height.toDouble()).toFloat()
        val anim = android.view.ViewAnimationUtils.createCircularReveal(
            view, centerX, centerY, 0f, maxRadius
        )
        anim.duration = 500
        anim.interpolator = FastOutSlowInInterpolator()
        view.visibility = View.VISIBLE
        anim.start()
    }

    // ============================================================
    // PROGRESS ANIMATION
    // ============================================================

    fun animateProgress(from: Int, to: Int, duration: Long = 1200, onUpdate: (Int) -> Unit) {
        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = duration
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { onUpdate(it.animatedValue as Int) }
        animator.start()
    }

    // ============================================================
    // COLOR TRANSITION
    // ============================================================

    fun animateBackgroundColor(view: View, fromColor: Int, toColor: Int, duration: Long = 400) {
        val colorAnim = ValueAnimator.ofArgb(fromColor, toColor)
        colorAnim.duration = duration
        colorAnim.addUpdateListener { view.setBackgroundColor(it.animatedValue as Int) }
        colorAnim.start()
    }
}
