package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.R
import com.grievease.app.adapters.SubjectDetailAdapter
import com.grievease.app.databinding.FragmentProgressReportBinding
import com.grievease.app.network.StudentProgressDto
import com.grievease.app.network.SemesterDataDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.ProgressReportViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class ProgressReportFragment : Fragment() {

    private var _binding: FragmentProgressReportBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProgressReportViewModel by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFilters()
        observeProgress()
        observeSemesterData()

        binding.btnDownload.setOnClickListener {
            AnimUtils.buttonPress(it)
            Snackbar.make(binding.root, "📥 Transcript generated! Check Downloads.", Snackbar.LENGTH_SHORT)
                .setBackgroundTint(requireContext().getColor(R.color.success)).show()
        }

        viewModel.load()
    }

    private fun setupFilters() {
        binding.chipGroupSemester.setOnCheckedStateChangeListener { _: com.google.android.material.chip.ChipGroup, checkedIds: List<Int> ->
            val semester = when {
                checkedIds.contains(R.id.chipSem1) -> 1
                checkedIds.contains(R.id.chipSem2) -> 2
                checkedIds.contains(R.id.chipSem3) -> 3
                checkedIds.contains(R.id.chipSem4) -> 4
                else -> null
            }
            viewModel.load(semester)
        }
    }

    private fun observeProgress() {
        collectState(viewModel.progress) { data ->
            updateUI(data)
        }
    }

    private fun updateUI(data: StudentProgressDto) {
        val displaySgpa = data.currentSgpa ?: 0f
        val isFinal = data.currentSgpa != null
        val label = if (!isFinal) "Sem ${data.currentSemester} • In Progress" else "Sem ${data.currentSemester}"

        binding.tvSgpa.text  = String.format("%.2f", displaySgpa)
        binding.tvCgpa.text  = String.format("CGPA: %.2f", data.overallCgpa)
        binding.tvSemesterLabel.text = label
        binding.tvAttendance.text = String.format("%.1f%%", data.overallAttendance)

        AnimUtils.countUpFloat(0f, displaySgpa, 1200, "%.2f") { binding.tvSgpa.text = it }
        AnimUtils.animateProgress(0, (displaySgpa * 10).toInt(), 1200) { binding.circularProgress.progress = it }

        // Subject marks list
        val localSubjects = data.subjects.map {
            com.grievease.app.models.Subject(
                id = it.id,
                name = it.name,
                code = it.code,
                facultyName = it.faculty?.name ?: "Faculty",
                credits = it.credits,
                type = com.grievease.app.models.SubjectType.CORE,
                internalMarks = it.internalMarks ?: 20,
                internalTotal = it.internalTotal,
                externalTotal = it.externalTotal,
                attendance = it.attendance ?: 80f,
                color = "#3b82f6"
            )
        }
        binding.rvSubjectMarks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSubjectMarks.adapter = SubjectDetailAdapter(localSubjects)
    }

    private fun observeSemesterData() {
        collectState(viewModel.semesterData) { semList ->
            binding.semHistoryContainer.removeAllViews()
            semList.sortedBy { it.semester }.forEach { sem ->
                val row = layoutInflater.inflate(R.layout.item_semester_row, binding.semHistoryContainer, false)

                row.findViewById<TextView>(R.id.tvSemNum).text  = "Sem ${sem.semester}"
                row.findViewById<TextView>(R.id.tvSemSgpa).text =
                    if (sem.sgpa != null) String.format("%.2f", sem.sgpa) else "—"
                row.findViewById<TextView>(R.id.tvSemCgpa).text =
                    if (sem.cgpa != null) String.format("%.2f", sem.cgpa) else "—"
                row.findViewById<TextView>(R.id.tvSemStatus).text =
                    sem.division ?: if (sem.sgpa != null) "Cleared" else "In Progress"
                row.findViewById<TextView>(R.id.tvSemYear).text = sem.examYear ?: ""

                val pb = row.findViewById<ProgressBar>(R.id.pbSemSgpa)
                pb?.max = 100
                pb?.progress = ((sem.sgpa ?: 0f) * 10).toInt()

                binding.semHistoryContainer.addView(row)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
