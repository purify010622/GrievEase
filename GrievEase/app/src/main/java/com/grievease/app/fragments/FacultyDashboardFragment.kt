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
import com.grievease.app.databinding.FragmentFacultyDashboardBinding
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.AdminDashboardViewModel
import com.grievease.app.viewmodels.ComplaintsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FacultyDashboardFragment : Fragment() {

    private var _binding: FragmentFacultyDashboardBinding? = null
    private val binding get() = _binding!!

    private val statsViewModel: AdminDashboardViewModel by viewModels { vmFactory }
    private val complaintsViewModel: ComplaintsViewModel  by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFacultyDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        observeStats()
        observeAssignedComplaints()
        setupQuickActions()

        statsViewModel.loadStats()
        complaintsViewModel.loadComplaints(refresh = true)
    }

    private fun setupGreeting() {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else      -> "Good Evening"
        }
        binding.tvGreeting?.text  = "$greeting! 👋"
        binding.tvDate?.text      = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    private fun observeStats() {
        collectState(viewModel = statsViewModel,
            flow    = statsViewModel.stats,
            shimmer = binding.shimmerStats
        ) { stats ->
            Handler(Looper.getMainLooper()).postDelayed({
                AnimUtils.countUp(0, stats.inProgress, 800) { binding.tvInProgressCount?.text = "$it" }
                AnimUtils.countUp(0, stats.resolved,   800) { binding.tvResolvedCount?.text   = "$it" }
                AnimUtils.countUp(0, stats.pending,    800) { binding.tvPendingCount?.text     = "$it" }
                AnimUtils.countUp(0, stats.overdue,    800) { binding.tvOverdueCount?.text     = "$it" }

                AnimUtils.scaleIn(binding.cardInProgress ?: return@postDelayed, 0)
                AnimUtils.scaleIn(binding.cardResolved   ?: return@postDelayed, 100)
                AnimUtils.scaleIn(binding.cardPending    ?: return@postDelayed, 200)
            }, 100)
        }
    }

    private fun observeAssignedComplaints() {
        collectState(
            flow      = complaintsViewModel.complaints,
            shimmer   = binding.shimmerComplaints,
            emptyView = binding.emptyAssigned
        ) { complaintsDto ->
            val mapped = complaintsDto.take(3).map { dto ->
                com.grievease.app.models.Complaint(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    category = when(dto.category) {
                        "Academic" -> com.grievease.app.models.ComplaintCategory.ACADEMIC
                        "Infrastructure" -> com.grievease.app.models.ComplaintCategory.INFRASTRUCTURE
                        "Faculty" -> com.grievease.app.models.ComplaintCategory.FACULTY
                        "Hostel" -> com.grievease.app.models.ComplaintCategory.HOSTEL
                        "Administration" -> com.grievease.app.models.ComplaintCategory.ADMINISTRATION
                        else -> com.grievease.app.models.ComplaintCategory.GENERAL
                    },
                    subCategory = dto.subCategory ?: "",
                    status = when(dto.status) {
                        "resolved" -> com.grievease.app.models.ComplaintStatus.RESOLVED
                        "in_progress" -> com.grievease.app.models.ComplaintStatus.IN_PROGRESS
                        else -> com.grievease.app.models.ComplaintStatus.PENDING
                    },
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt,
                    studentName = dto.student?.name,
                    assignedToName = dto.assignedTo?.name
                )
            }

            if (mapped.isEmpty()) {
                binding.emptyAssigned.visibility = View.VISIBLE
                binding.rvAssignedComplaints.visibility = View.GONE
            } else {
                binding.emptyAssigned.visibility = View.GONE
                binding.rvAssignedComplaints.visibility = View.VISIBLE
                binding.rvAssignedComplaints.layoutManager = LinearLayoutManager(requireContext())
                binding.rvAssignedComplaints.adapter = ComplaintMiniAdapter(mapped) { complaint ->
                    val intent = Intent(requireContext(), ComplaintDetailActivity::class.java)
                    intent.putExtra("complaint_id", complaint.id)
                    startActivity(intent)
                }
            }
        }
    }

    private fun setupQuickActions() {
        binding.btnRaiseComplaint.setOnClickListener {
            startActivity(Intent(requireContext(), RaiseComplaintActivity::class.java))
        }
        binding.btnViewAll.setOnClickListener {
            // Logic to navigate or filter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Helper so collectState extension can infer the fragment
    private fun <T> collectState(
        viewModel: androidx.lifecycle.ViewModel,
        flow: kotlinx.coroutines.flow.StateFlow<com.grievease.app.viewmodels.UiState<T>>,
        shimmer: com.facebook.shimmer.ShimmerFrameLayout? = null,
        emptyView: View? = null,
        onSuccess: (T) -> Unit
    ) = this.collectState(flow, shimmer, emptyView, onSuccess = onSuccess)
}
