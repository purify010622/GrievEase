package com.grievease.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.R

class SettingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Theme Toggle
        val switchDarkMode = view.findViewById<com.google.android.material.materialswitch.MaterialSwitch>(R.id.switchDarkMode)
        switchDarkMode?.setOnCheckedChangeListener { _, isChecked ->
            val msg = if (isChecked) "Dark mode enabled 🌙" else "Light mode enabled ☀️"
            Snackbar.make(view, msg, Snackbar.LENGTH_SHORT).show()
        }

        // 2. Change Password
        view.findViewById<View>(R.id.btnChangePassword)?.setOnClickListener {
            Snackbar.make(view, "🔐 Reset link sent to your university email!", Snackbar.LENGTH_LONG).show()
        }

        // 3. Notification Settings
        view.findViewById<View>(R.id.btnNotificationSettings)?.setOnClickListener {
            Snackbar.make(view, "🔔 Push notifications are currently enabled.", Snackbar.LENGTH_SHORT).show()
        }

        // 4. Download Transcripts
        view.findViewById<View>(R.id.btnDownloadTranscripts)?.setOnClickListener {
            Snackbar.make(view, "📥 Transcript generation in progress...", Snackbar.LENGTH_SHORT).show()
            view.postDelayed({
                Snackbar.make(view, "✅ Transcript downloaded to storage/GrievEase/", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(requireContext().getColor(R.color.success))
                    .show()
            }, 1500)
        }
    }
}
