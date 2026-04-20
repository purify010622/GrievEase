package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.grievease.app.R
import com.grievease.app.activities.AdminComplaintDetailActivity
import com.grievease.app.adapters.ComplaintMiniAdapter
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.AdminComplaintsViewModel
import com.grievease.app.viewmodels.AdminDashboardViewModel

class AdminDashboardFragment : Fragment() {

    private val statsVm: AdminDashboardViewModel    by viewModels { vmFactory }
    private val complaintsVm: AdminComplaintsViewModel by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_admin_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeStats(view)
        observeUnassigned(view)

        statsVm.loadStats()
        complaintsVm.loadUnassigned()
    }

    private fun observeStats(view: View) {
        collectState(statsVm.stats) { stats ->
            Handler(Looper.getMainLooper()).postDelayed({
                AnimUtils.countUp(0, stats.total,      1000) { view.findViewById<TextView>(R.id.tvTotalCount)?.text          = "$it" }
                AnimUtils.countUp(0, stats.pending,    1000) { view.findViewById<TextView>(R.id.tvAdminPendingCount)?.text    = "$it" }
                AnimUtils.countUp(0, stats.inProgress, 1000) { view.findViewById<TextView>(R.id.tvAdminInProgressCount)?.text = "$it" }
                AnimUtils.countUp(0, stats.resolved,   1000) { view.findViewById<TextView>(R.id.tvAdminResolvedCount)?.text   = "$it" }

                val pct = stats.resolutionRate.toInt()
                val progressBar = view.findViewById<LinearProgressIndicator>(R.id.progressResolution)
                val tvRate = view.findViewById<TextView>(R.id.tvResolutionRate)
                progressBar?.progress = 0
                AnimUtils.animateProgress(0, pct, 1200) { progressBar?.progress = it }
                tvRate?.text = "${pct}%"

                // Overdue danger card shake animation
                if (stats.overdue > 0) {
                    view.findViewById<View>(R.id.cardOverdue)?.let { AnimUtils.shakeView(it) }
                    view.findViewById<TextView>(R.id.tvOverdueCount)?.text = "${stats.overdue}"
                }
            }, 300)
        }
    }

    private fun observeUnassigned(view: View) {
        collectState(complaintsVm.unassigned) { complaintsDto ->
            val rv = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvRecentActivity)
            rv?.layoutManager = LinearLayoutManager(requireContext())
            
            val mapped = complaintsDto.take(5).map { dto ->
                com.grievease.app.models.Complaint(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    category = when(dto.category) {
                        "Academic" -> com.grievease.app.models.ComplaintCategory.ACADEMIC
                        "Infrastructure" -> com.grievease.app.models.ComplaintCategory.INFRASTRUCTURE
                        "Hostel" -> com.grievease.app.models.ComplaintCategory.HOSTEL
                        "Administration" -> com.grievease.app.models.ComplaintCategory.ADMINISTRATION
                        "Faculty" -> com.grievease.app.models.ComplaintCategory.FACULTY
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

            rv?.adapter = ComplaintMiniAdapter(mapped) { complaint ->
                val intent = Intent(requireContext(), AdminComplaintDetailActivity::class.java)
                intent.putExtra("complaint_id", complaint.id)
                startActivity(intent)
            }
        }
    }
}
