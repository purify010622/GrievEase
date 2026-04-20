package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import com.google.android.material.chip.ChipGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.activities.SyllabusDetailActivity
import com.grievease.app.adapters.SubjectAdapter
import com.grievease.app.databinding.FragmentSyllabusBinding
import com.grievease.app.network.SubjectDto
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.SyllabusViewModel

class SyllabusFragment : Fragment() {

    private var _binding: FragmentSyllabusBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SyllabusViewModel by viewModels { vmFactory }

    private var allSubjects = listOf<SubjectDto>()
    private var selectedType: String? = null
    private var searchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSyllabusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSearch()
        setupTypeFilter()
        setupSwipeRefresh()
        observeSyllabus()

        refresh()
    }

    private fun refresh() {
        viewModel.loadSyllabus(semester = null, branch = null)
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh?.setOnRefreshListener {
            refresh()
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s.toString().trim()
                renderFiltered()
            }
        })
    }

    private fun setupTypeFilter() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _: ChipGroup, checkedIds: List<Int> ->
            selectedType = when {
                checkedIds.contains(R.id.chipCore)     -> "core"
                checkedIds.contains(R.id.chipElective) -> "elective"
                checkedIds.contains(R.id.chipLab)      -> "lab"
                else                                   -> null
            }
            renderFiltered()
        }
    }

    private fun observeSyllabus() {
        collectState(viewModel.subjects, shimmer = null) { subjects ->
            binding.swipeRefresh?.isRefreshing = false
            allSubjects = subjects
            renderFiltered()
        }
    }

    private fun renderFiltered() {
        val rv = binding.rvSubjects

        var filtered = allSubjects
        if (selectedType != null) {
            filtered = filtered.filter { it.type.lowercase() == selectedType }
        }
        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.code.contains(searchQuery, ignoreCase = true)
            }
        }

        val mapped = filtered.map { dto ->
            com.grievease.app.models.Subject(
                id = dto.id,
                code = dto.code,
                name = dto.name,
                facultyName = dto.faculty?.name ?: "TBA",
                credits = dto.credits,
                type = when (dto.type.lowercase()) {
                    "elective" -> com.grievease.app.models.SubjectType.ELECTIVE
                    "lab"      -> com.grievease.app.models.SubjectType.LAB
                    else       -> com.grievease.app.models.SubjectType.CORE
                },
                internalMarks = dto.internalMarks ?: 20,
                internalTotal = dto.internalTotal,
                externalTotal = dto.externalTotal,
                attendance = dto.attendance ?: 80f,
                color = "#3b82f6"
            )
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = SubjectAdapter(mapped) { subject ->
            val intent = Intent(requireContext(), SyllabusDetailActivity::class.java)
            intent.putExtra("EXTRA_SUBJECT_ID", subject.id)
            startActivity(intent)
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
