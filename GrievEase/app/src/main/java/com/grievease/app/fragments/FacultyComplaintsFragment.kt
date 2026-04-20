package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.tabs.TabLayout
import com.grievease.app.R
import com.grievease.app.activities.FacultyComplaintDetailActivity
import com.grievease.app.adapters.ComplaintMiniAdapter
import com.grievease.app.databinding.FragmentFacultyComplaintsBinding
import com.grievease.app.network.ComplaintDto
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.ComplaintsViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FacultyComplaintsFragment : Fragment() {

    private var _binding: FragmentFacultyComplaintsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ComplaintsViewModel by viewModels { vmFactory }

    private var searchDebounceJob: Job? = null
    private var currentStatus: String? = null
    private var allLoaded = listOf<ComplaintDto>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFacultyComplaintsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTabs()
        setupSearch()
        setupSwipeRefresh()
        observeComplaints()

        viewModel.loadComplaints(refresh = true)
    }

    private fun setupTabs() {
        binding.tabLayout?.apply {
            addTab(newTab().setText("All"))
            addTab(newTab().setText("Pending"))
            addTab(newTab().setText("In Progress"))
            addTab(newTab().setText("Resolved"))
        }

        binding.tabLayout?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentStatus = when (tab?.position) {
                    1 -> "pending"
                    2 -> "in_progress"
                    3 -> "resolved"
                    else -> null
                }
                viewModel.loadComplaints(status = currentStatus, refresh = true)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupSearch() {
        binding.etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchDebounceJob?.cancel()
                val query = s.toString().trim()
                searchDebounceJob = MainScope().launch {
                    delay(300)
                    val filtered = if (query.isEmpty()) allLoaded
                    else allLoaded.filter {
                        it.title.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
                    }
                    updateAdapter(filtered)
                }
            }
        })
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh?.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh?.setOnRefreshListener {
            viewModel.loadComplaints(status = currentStatus, refresh = true)
        }
    }

    private fun observeComplaints() {
        collectState(
            viewModel.complaints,
            shimmer   = binding.shimmerComplaints,
            emptyView = binding.emptyView
        ) { complaints ->
            binding.swipeRefresh?.isRefreshing = false
            allLoaded = complaints
            updateAdapter(complaints)
        }
    }

    private fun updateAdapter(list: List<com.grievease.app.network.ComplaintDto>) {
        if (list.isEmpty()) {
            binding.rvComplaints?.visibility = View.GONE
            binding.emptyView?.visibility    = View.VISIBLE
        } else {
            binding.rvComplaints?.visibility = View.VISIBLE
            binding.emptyView?.visibility    = View.GONE
            
            val mapped = list.map { dto ->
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

            val adapter = ComplaintMiniAdapter(mapped) { complaint ->
                val intent = Intent(requireContext(), FacultyComplaintDetailActivity::class.java)
                intent.putExtra("complaint_id", complaint.id)
                startActivity(intent)
            }
            binding.rvComplaints?.layoutManager = LinearLayoutManager(requireContext())
            binding.rvComplaints?.adapter = adapter
        }
    }

    override fun onDestroyView() {
        searchDebounceJob?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
