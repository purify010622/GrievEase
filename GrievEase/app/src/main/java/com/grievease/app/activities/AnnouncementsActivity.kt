package com.grievease.app.activities

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.adapters.AnnouncementAdapter
import com.grievease.app.databinding.ActivityAnnouncementsBinding
import com.grievease.app.network.CreateAnnouncementRequest
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.viewmodels.AnnouncementsViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class AnnouncementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementsBinding

    private val viewModel: AnnouncementsViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    private val selectedTargets = mutableListOf("all")
    private var isAdminMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Detect role
        val tokenManager = (application as GrievEaseApp).tokenManager
        val role = runBlocking { tokenManager.getUserRole() } ?: "student"
        isAdminMode = role == "admin"

        setupToolbar()
        setupTabs()
        setupCreateForm()
        observeAnnouncements()
        observeCreateState()

        viewModel.load()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun setupTabs() {
        if (!isAdminMode) {
            binding.tabLayout?.visibility = View.GONE
            binding.createForm?.visibility = View.GONE
            return
        }
        binding.tabLayout?.apply {
            addTab(newTab().setText("History"))
            addTab(newTab().setText("Create"))
        }
        binding.tabLayout?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.rvAnnouncements.visibility = View.VISIBLE
                        binding.createForm?.visibility     = View.GONE
                        viewModel.load()
                    }
                    1 -> {
                        binding.rvAnnouncements.visibility = View.GONE
                        binding.createForm?.visibility     = View.VISIBLE
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupCreateForm() {
        if (!isAdminMode) return

        // Target chips
        binding.chipAll?.setOnCheckedChangeListener { _, checked ->
            if (checked) selectedTargets.apply { clear(); add("all") }
            else selectedTargets.remove("all")
        }
        binding.chipStudents?.setOnCheckedChangeListener { _, checked ->
            if (checked) { selectedTargets.remove("all"); selectedTargets.add("student") }
            else selectedTargets.remove("student")
        }
        binding.chipFaculty?.setOnCheckedChangeListener { _, checked ->
            if (checked) { selectedTargets.remove("all"); selectedTargets.add("faculty") }
            else selectedTargets.remove("faculty")
        }

        // Send Now
        binding.btnSendNow?.setOnClickListener {
            AnimUtils.buttonPress(it)
            val title   = binding.etTitle?.text.toString().trim()
            val message = binding.etMessage?.text.toString().trim()
            if (title.isEmpty() || message.isEmpty()) {
                Snackbar.make(binding.root, "Please fill title and message", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.createAnnouncement(title, message, selectedTargets.toList())
        }

        // Schedule (simplified — same as send with scheduledAt note)
        binding.btnSchedule?.setOnClickListener {
            AnimUtils.buttonPress(it)
            Snackbar.make(binding.root, "Scheduling not yet connected to date picker", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun observeAnnouncements() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.announcements.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.shimmerAnnouncements?.startShimmer()
                            binding.shimmerAnnouncements?.visibility = View.VISIBLE
                            binding.rvAnnouncements.visibility = View.GONE
                        }
                        is UiState.Success -> {
                            binding.shimmerAnnouncements?.stopShimmer()
                            binding.shimmerAnnouncements?.visibility = View.GONE
                            binding.rvAnnouncements.visibility = View.VISIBLE
                            binding.rvAnnouncements.layoutManager = LinearLayoutManager(this@AnnouncementsActivity)
                            binding.rvAnnouncements.adapter = AnnouncementAdapter(state.data)
                        }
                        is UiState.Error -> {
                            binding.shimmerAnnouncements?.stopShimmer()
                            binding.shimmerAnnouncements?.visibility = View.GONE
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun observeCreateState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.createState.collect { state ->
                    val btn = binding.btnSendNow
                    when (state) {
                        is UiState.Loading -> {
                            btn?.isEnabled = false
                            btn?.text = "Sending..."
                        }
                        is UiState.Success -> {
                            btn?.isEnabled = true
                            btn?.text = "Send Now"
                            binding.etTitle?.setText("")
                            binding.etMessage?.setText("")
                            Snackbar.make(binding.root, "✅ Announcement sent!", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(getColor(R.color.success)).show()
                            // Switch to History tab
                            binding.tabLayout?.getTabAt(0)?.select()
                            viewModel.load()
                        }
                        is UiState.Error -> {
                            btn?.isEnabled = true
                            btn?.text = "Send Now"
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        else -> {
                            btn?.isEnabled = true
                            btn?.text = "Send Now"
                        }
                    }
                }
            }
        }
    }
}
