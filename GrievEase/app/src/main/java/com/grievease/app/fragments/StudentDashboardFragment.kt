package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.grievease.app.R
import com.grievease.app.activities.ComplaintDetailActivity
import com.grievease.app.activities.RaiseComplaintActivity
import com.grievease.app.adapters.ComplaintMiniAdapter
import com.grievease.app.databinding.FragmentStudentDashboardBinding
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.StudentDashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudentDashboardFragment : Fragment() {

    private var _binding: FragmentStudentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StudentDashboardViewModel by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupToolbar()
        setupProfileClick()
        setupViewAllButtons()
        setupQuickActions()
        observeStats()
        observeRecentComplaints()

        viewModel.loadDashboard()
    }

    private fun setupViewAllButtons() {
        // This Semester -> navigate to Progress Report
        binding.tvViewAllMarks.setOnClickListener {
            AnimUtils.buttonPress(it)
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left,
                    R.anim.slide_in_left, R.anim.slide_out_right)
                .replace(R.id.fragmentContainer, ProgressReportFragment())
                .addToBackStack(null)
                .commit()
        }

        // Recent Complaints -> navigate to Complaints tab via BottomNav
        binding.tvViewAllComplaints.setOnClickListener {
            AnimUtils.buttonPress(it)
            requireActivity()
                .findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
                ?.selectedItemId = R.id.nav_complaints
        }
    }

    private fun setupToolbar() {
        binding.btnMenu.setOnClickListener {
            val popup = androidx.appcompat.widget.PopupMenu(requireContext(), it)
            popup.menuInflater.inflate(R.menu.menu_dashboard, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_logout -> {
                        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Logout")
                            .setMessage("Are you sure you want to logout?")
                            .setPositiveButton("Logout") { _, _ ->
                                com.grievease.app.utils.AppNavigator.logout(requireContext())
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                        true
                    }
                    R.id.action_profile, R.id.action_settings -> {
                        navigateToProfile()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun setupProfileClick() {
        binding.ivProfile.setOnClickListener {
            AnimUtils.buttonPress(it)
            navigateToProfile()
        }
    }

    private fun navigateToProfile() {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right)
            .replace(R.id.fragmentContainer, ProfileFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun setupGreeting() {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else      -> "Good Evening"
        }
        // Name will be updated when profile loads; we use a placeholder for speed
        binding.tvGreeting.text = "$greeting! 👋"
        binding.tvDate.text = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
    }

    private fun observeStats() {
        collectState(viewModel.stats, shimmer = null) { stats ->
            Handler(Looper.getMainLooper()).postDelayed({
                AnimUtils.countUp(0, stats.pending,    800) { binding.tvPendingCount.text    = "$it" }
                AnimUtils.countUp(0, stats.inProgress, 800) { binding.tvInProgressCount.text = "$it" }
                AnimUtils.countUp(0, stats.resolved,   800) { binding.tvResolvedCount.text   = "$it" }

                AnimUtils.scaleIn(binding.cardPending,    delay = 0)
                AnimUtils.scaleIn(binding.cardInProgress, delay = 100)
                AnimUtils.scaleIn(binding.cardResolved,   delay = 200)
            }, 100)
        }
    }

    private fun observeRecentComplaints() {
        collectState(
            viewModel.recentComplaints,
            shimmer    = null,
            emptyView  = null
        ) { complaints ->
            val mappedComplaints = complaints.map { dto ->
                com.grievease.app.models.Complaint(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    category = when(dto.category.lowercase()) {
                        "academic" -> com.grievease.app.models.ComplaintCategory.ACADEMIC
                        "infrastructure" -> com.grievease.app.models.ComplaintCategory.INFRASTRUCTURE
                        "hostel" -> com.grievease.app.models.ComplaintCategory.HOSTEL
                        "administration" -> com.grievease.app.models.ComplaintCategory.ADMINISTRATION
                        "faculty" -> com.grievease.app.models.ComplaintCategory.FACULTY
                        else -> com.grievease.app.models.ComplaintCategory.OTHER
                    },
                    subCategory = dto.subCategory ?: "",
                    status = when(dto.status) {
                        "resolved" -> com.grievease.app.models.ComplaintStatus.RESOLVED
                        "in_progress" -> com.grievease.app.models.ComplaintStatus.IN_PROGRESS
                        else -> com.grievease.app.models.ComplaintStatus.PENDING
                    },
                    priority = com.grievease.app.models.ComplaintPriority.MEDIUM,
                    studentId = dto.student?.id ?: "",
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt,
                    attachments = dto.attachments,
                    chatUnreadCount = dto.chatUnreadCount
                )
            }
            val adapter = ComplaintMiniAdapter(mappedComplaints) { complaint ->
                val intent = Intent(requireContext(), ComplaintDetailActivity::class.java)
                intent.putExtra("complaint_id", complaint.id)
                startActivity(intent)
                requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }
            binding.rvRecentComplaints.layoutManager = LinearLayoutManager(requireContext())
            binding.rvRecentComplaints.adapter = adapter
        }
    }

    private fun setupQuickActions() {
        val actionCards = listOf(
            binding.cardActionRaise,
            binding.cardActionSyllabus,
            binding.cardActionProgress,
            binding.cardActionNotifications
        )

        actionCards.forEach { card ->
            card.setOnClickListener {
                AnimUtils.buttonPress(it)
                Handler(Looper.getMainLooper()).postDelayed({
                    when (card.id) {
                        R.id.cardActionRaise -> {
                            startActivity(Intent(requireContext(), RaiseComplaintActivity::class.java))
                            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                        }
                        R.id.cardActionSyllabus -> {
                            requireActivity()
                                .findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
                                ?.selectedItemId = R.id.nav_syllabus
                        }
                        R.id.cardActionProgress -> {
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left,
                                    R.anim.slide_in_left, R.anim.slide_out_right)
                                .replace(R.id.fragmentContainer, ProgressReportFragment())
                                .addToBackStack(null).commit()
                        }
                        R.id.cardActionNotifications -> {
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left,
                                    R.anim.slide_in_left, R.anim.slide_out_right)
                                .replace(R.id.fragmentContainer, NotificationsFragment())
                                .addToBackStack(null).commit()
                        }
                    }
                }, 200)
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            AnimUtils.staggeredScaleIn(actionCards, 80)
        }, 600)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
