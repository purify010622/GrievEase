package com.grievease.app.fragments

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.R
import com.grievease.app.databinding.FragmentProfileBinding
import com.grievease.app.network.UserDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.AppNavigator
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.grievease.app.viewmodels.ProfileViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupLogout()
        setupActionButtons()
        observeProfile()

        viewModel.loadProfile()
    }

    // ── Profile data ─────────────────────────────────────────────────────────────
    private fun observeProfile() {
        collectState(viewModel.profile, shimmer = null) { user ->
            populateData(user)
        }

        // Observe Update State (existing)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.updateState.collect { state ->
                    when (state) {
                        is UiState.Success -> {
                            Snackbar.make(binding.root, "✅ Profile updated successfully!", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(requireContext().getColor(R.color.success)).show()
                            viewModel.loadProfile()
                        }
                        is UiState.Error -> {
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                        }
                        else -> {}
                    }
                }
            }
        }

        // Observe Change Password State
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.changePasswordState.collect { state ->
                    when (state) {
                        is UiState.Success -> {
                            Snackbar.make(binding.root, "✅ Password changed successfully!", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(requireContext().getColor(R.color.success)).show()
                        }
                        is UiState.Error -> {
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun populateData(user: UserDto) {
        binding.tvName.text = user.name ?: "N/A"
        binding.tvEmail.text = user.email ?: "N/A"
        binding.tvPhone.text = user.phone ?: "N/A"

        if (user.role == "faculty" || user.role == "admin") {
            binding.tvRollNo.text   = user.employeeId ?: "N/A"
            binding.tvBranch.text   = user.department ?: "N/A"
            binding.tvSemester.text = user.designation ?: "N/A"
            binding.tvDivision.text = user.role.replaceFirstChar { it.uppercase() }
        } else {
            binding.tvRollNo.text   = user.rollNo ?: "N/A"
            binding.tvBranch.text   = (user.branch ?: "N/A").uppercase()
            binding.tvSemester.text = "Semester ${user.semester ?: "?"}"
            binding.tvDivision.text = "Division ${user.division ?: "A"}"
        }
    }

    // ── Action Buttons ────────────────────────────────────────────────────────────
    private fun setupActionButtons() {

        // ① Change Password
        binding.btnChangePassword.setOnClickListener {
            AnimUtils.buttonPress(it)
            showChangePasswordDialog()
        }

        // ② Notification Settings
        binding.btnNotificationSettings.setOnClickListener {
            AnimUtils.buttonPress(it)
            // Navigate to Settings fragment
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left,
                    R.anim.slide_in_left, R.anim.slide_out_right)
                .replace(R.id.fragmentContainer, SettingsFragment())
                .addToBackStack(null)
                .commit()
        }

        // ③ Download Transcripts
        binding.btnTranscripts.setOnClickListener {
            AnimUtils.buttonPress(it)
            val snack = Snackbar.make(binding.root, "📥 Generating transcript...", Snackbar.LENGTH_INDEFINITE)
                    .setBackgroundTint(requireContext().getColor(R.color.primary))
            snack.show()

            // Simulate async download delay
            Handler(Looper.getMainLooper()).postDelayed({
                if (!isDetached) {
                    snack.dismiss()
                    Snackbar.make(binding.root, "✅ Transcript saved to Downloads folder", Snackbar.LENGTH_LONG)
                        .setBackgroundTint(requireContext().getColor(R.color.success))
                        .setAction("VIEW") {
                             // dummy intent to show success
                        }
                        .show()
                }
            }, 2000)
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val etCurrent = dialogView.findViewById<EditText>(R.id.etCurrentPassword)
        val etNew     = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirm = dialogView.findViewById<EditText>(R.id.etConfirmPassword)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("🔒 Change Password")
            .setView(dialogView)
            .setPositiveButton("Change") { _, _ ->
                val current = etCurrent.text.toString().trim()
                val new     = etNew.text.toString().trim()
                val confirm = etConfirm.text.toString().trim()

                when {
                    current.isEmpty() || new.isEmpty() ->
                        Snackbar.make(binding.root, "Please fill all fields", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                    new != confirm ->
                        Snackbar.make(binding.root, "Passwords don't match", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                    new.length < 6 ->
                        Snackbar.make(binding.root, "Password must be at least 6 characters", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                    else -> {
                        viewModel.changePassword(current, new)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ── Logout ─────────────────────────────────────────────────────────────────
    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            AnimUtils.buttonPress(it)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.logout_confirm))
                .setMessage(getString(R.string.logout_subtitle))
                .setPositiveButton(getString(R.string.logout)) { _, _ ->
                    AppNavigator.logout(requireContext())
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
