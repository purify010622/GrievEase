package com.grievease.app.utils

import android.content.Context
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.activities.LoginActivity
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.content.Intent

/**
 * STEP 4 — Fragment Extension Helpers
 *
 * These utilities let every Fragment observe a StateFlow<UiState<T>> with
 * a single function call, handling Loading / Error / Unauthorized / Success
 * with shimmer, Snackbar, and auto-logout all in one place.
 *
 * Usage in a Fragment:
 *   collectState(viewModel.complaints) { list ->
 *       adapter.submitList(list)
 *   }
 */

/**
 * Collects a StateFlow<UiState<T>> inside lifecycleScope, respecting the
 * fragment's STARTED lifecycle state. Handles all states automatically.
 *
 * @param flow           The StateFlow to observe.
 * @param shimmer        Optional ShimmerFrameLayout to show/hide.
 * @param emptyView      Optional view to show when list is empty.
 * @param rootView       The root view for Snackbar (defaults to requireView()).
 * @param onSuccess      Called with the unwrapped data on UiState.Success.
 */
fun <T> Fragment.collectState(
    flow: StateFlow<UiState<T>>,
    shimmer: ShimmerFrameLayout? = null,
    emptyView: View? = null,
    rootView: View? = null,
    onSuccess: (T) -> Unit
) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        shimmer?.startShimmer()
                        shimmer?.visibility = View.VISIBLE
                        emptyView?.visibility = View.GONE
                    }

                    is UiState.Success -> {
                        shimmer?.stopShimmer()
                        shimmer?.visibility = View.GONE
                        onSuccess(state.data)

                        // Auto-hide empty view — caller manages it explicitly if needed
                        val isEmpty = when (val d = state.data) {
                            is List<*> -> d.isEmpty()
                            else -> false
                        }
                        emptyView?.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    }

                    is UiState.Error -> {
                        shimmer?.stopShimmer()
                        shimmer?.visibility = View.GONE
                        val root = rootView ?: view ?: return@collect
                        Snackbar.make(root, state.message, Snackbar.LENGTH_LONG)
                            .setAction("Retry") { /* caller-handled via refresh */ }
                            .show()
                    }

                    is UiState.Unauthorized -> {
                        shimmer?.stopShimmer()
                        shimmer?.visibility = View.GONE
                        navigateToLogin()
                    }

                    is UiState.Idle -> { /* do nothing */ }
                }
            }
        }
    }
}

/** Auto-logout: clear tokens and send user to LoginActivity */
fun Fragment.navigateToLogin() {
    viewLifecycleOwner.lifecycleScope.launch {
        val app = requireActivity().application as GrievEaseApp
        app.tokenManager.clearTokens()
    }
    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    startActivity(intent)
    requireActivity().finish()
}

/** Quick Snackbar helper */
fun Fragment.showSnackbar(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    view?.let { Snackbar.make(it, message, duration).show() }
}

/** Get the ViewModelFactory from Application */
val Fragment.vmFactory get() = (requireActivity().application as GrievEaseApp).vmFactory
