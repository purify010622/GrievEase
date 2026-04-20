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
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.grievease.app.R
import com.grievease.app.adapters.UserManagementAdapter
import com.grievease.app.network.UserDto
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.UiState
import com.grievease.app.viewmodels.UserManagementViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StudentManagementFragment : Fragment() {

    private val viewModel: UserManagementViewModel by viewModels { vmFactory }

    private var allStudents = listOf<UserDto>()
    private var allFaculty  = listOf<UserDto>()
    private var allPending  = listOf<UserDto>()
    private var currentTab  = 0
    private var searchDebounceJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_student_management, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTabs(view)
        setupSearch(view)
        observeStudents(view)
        observeFaculty(view)
        observePending(view)
        observeActionState()

        viewModel.loadAll()
    }

    private fun setupTabs(view: View) {
        view.findViewById<TabLayout>(R.id.tabLayout)?.apply {
            addTab(newTab().setText("Students"))
            addTab(newTab().setText("Faculty"))
            addTab(newTab().setText("Pending"))
        }
        view.findViewById<TabLayout>(R.id.tabLayout)?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                refreshCurrentTab(view)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupSearch(view: View) {
        view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearch)
            ?.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    searchDebounceJob?.cancel()
                    searchDebounceJob = MainScope().launch {
                        delay(300)
                        refreshCurrentTab(view, s.toString().trim())
                    }
                }
            })
    }

    private fun observeStudents(view: View) {
        collectState(viewModel.students) { list ->
            allStudents = list
            if (currentTab == 0) updateRecycler(view, filter(list, ""))
        }
    }

    private fun observeFaculty(view: View) {
        collectState(viewModel.faculty) { list ->
            allFaculty = list
            if (currentTab == 1) updateRecycler(view, filter(list, ""))
        }
    }

    private fun observePending(view: View) {
        collectState(viewModel.pending) { list ->
            allPending = list
            if (currentTab == 2) updatePendingRecycler(view, list)
        }
    }

    private fun observeActionState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.actionState.collect { state ->
                    when (state) {
                        is UiState.Success -> {
                            Snackbar.make(requireView(), "✅ Action completed", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(requireContext().getColor(R.color.success)).show()
                            viewModel.loadAll() // refresh
                        }
                        is UiState.Error -> {
                            Snackbar.make(requireView(), state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(requireContext().getColor(R.color.danger)).show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun refreshCurrentTab(view: View, query: String = "") {
        when (currentTab) {
            0 -> updateRecycler(view, filter(allStudents, query))
            1 -> updateRecycler(view, filter(allFaculty, query))
            2 -> updatePendingRecycler(view, filter(allPending, query))
        }
    }

    private fun filter(list: List<UserDto>, query: String): List<UserDto> {
        if (query.isEmpty()) return list
        return list.filter {
            it.name?.contains(query, ignoreCase = true) == true ||
            it.email?.contains(query, ignoreCase = true) == true ||
            it.rollNo?.contains(query, ignoreCase = true) == true ||
            it.employeeId?.contains(query, ignoreCase = true) == true
        }
    }

    private fun updateRecycler(view: View, list: List<UserDto>) {
        val rv    = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvUsers) ?: return
        val empty = view.findViewById<View>(R.id.emptyView)
        if (list.isEmpty()) {
            rv.visibility    = View.GONE
            empty?.visibility = View.VISIBLE
        } else {
            rv.visibility    = View.VISIBLE
            empty?.visibility = View.GONE
            rv.layoutManager = LinearLayoutManager(requireContext())
            
            val mapped = list.map { it.toModel() }
            rv.adapter = UserManagementAdapter(mapped, onOptionsClick = { user, _ ->
                viewModel.deactivateUser(user.id)
            })
        }
    }

    private fun updatePendingRecycler(view: View, list: List<UserDto>) {
        val rv    = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvUsers) ?: return
        val empty = view.findViewById<View>(R.id.emptyView)
        if (list.isEmpty()) {
            rv.visibility    = View.GONE
            empty?.visibility = View.VISIBLE
        } else {
            rv.visibility    = View.VISIBLE
            empty?.visibility = View.GONE
            rv.layoutManager = LinearLayoutManager(requireContext())
            
            val mapped = list.map { it.toModel() }
            rv.adapter = UserManagementAdapter(mapped, onOptionsClick = { user, _ ->
                viewModel.approveUser(user.id)
            })
        }
    }

    override fun onDestroyView() {
        searchDebounceJob?.cancel()
        super.onDestroyView()
    }

    private fun UserDto.toModel() = com.grievease.app.models.User(
        id = this.id,
        name = this.name,
        email = this.email,
        phone = this.phone,
        role = when (this.role) {
            "student" -> com.grievease.app.models.UserRole.STUDENT
            "faculty" -> com.grievease.app.models.UserRole.FACULTY
            else -> com.grievease.app.models.UserRole.ADMIN
        },
        profileImage = this.profilePhoto,
        isActive = this.isActive,
        rollNo = this.rollNo,
        branch = this.branch,
        division = this.division,
        semester = this.semester,
        academicYear = this.academicYear,
        employeeId = this.employeeId,
        designation = this.designation,
        department = this.department
    )
}
