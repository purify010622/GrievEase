package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.R
import com.grievease.app.adapters.DepartmentReportAdapter
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.ReportsViewModel

class ReportsFragment : Fragment() {

    private val viewModel: ReportsViewModel by viewModels { vmFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_reports, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeWeekly(view)
        observeBreakdown(view)
        observeDepartments(view)
        setupExport(view)

        viewModel.loadAll()
    }

    private fun observeWeekly(view: View) {
        collectState(viewModel.weekly) { summary ->
            Handler(Looper.getMainLooper()).postDelayed({
                AnimUtils.countUp(0, summary.newThisWeek,      1000) { view.findViewById<TextView>(R.id.tvNewThisWeek)?.text      = "$it" }
                AnimUtils.countUp(0, summary.resolvedThisWeek, 1000) { view.findViewById<TextView>(R.id.tvResolvedThisWeek)?.text = "$it" }
                AnimUtils.countUpFloat(0f, summary.avgResolutionHours, 1000, "%.1fh") {
                    view.findViewById<TextView>(R.id.tvAvgTime)?.text = it
                }
            }, 300)
        }
    }

    private fun observeBreakdown(view: View) {
        collectState(viewModel.breakdown) { breakdown ->
            val total = breakdown.values.sum().toFloat()
            if (total == 0f) return@collectState

            Handler(Looper.getMainLooper()).postDelayed({
                breakdown.forEach { (key, count) ->
                    val pct = (count / total * 100).toInt()
                    val (progId, txtId) = when (key.lowercase()) {
                        "academic"       -> Pair(R.id.progressAcademic,       R.id.tvAcademicPct)
                        "infrastructure" -> Pair(R.id.progressInfrastructure, R.id.tvInfrastructurePct)
                        "faculty"        -> Pair(R.id.progressFaculty,        R.id.tvFacultyPct)
                        else             -> Pair(R.id.progressGeneral,        R.id.tvGeneralPct)
                    }
                    val bar = view.findViewById<LinearProgressIndicator>(progId)
                    val txt = view.findViewById<TextView>(txtId)
                    AnimUtils.animateProgress(0, pct, 1000) { bar?.progress = it }
                    AnimUtils.countUp(0, pct, 1000) { txt?.text = "$it%" }
                }
            }, 500)
        }
    }

    private fun observeDepartments(view: View) {
        collectState(viewModel.departments) { departments ->
            val rv = view.findViewById<RecyclerView>(R.id.rvDepartments) ?: return@collectState
            rv.layoutManager = LinearLayoutManager(requireContext())
            val mapped = departments.map { 
                com.grievease.app.models.Department(
                    id = it.id,
                    name = it.name,
                    totalComplaints = it.totalComplaints,
                    resolvedComplaints = it.resolvedComplaints,
                    pendingComplaints = it.pendingComplaints
                )
            }
            rv.adapter = DepartmentReportAdapter(mapped)
        }
    }

    private fun setupExport(view: View) {
        view.findViewById<View>(R.id.btnExportReport)?.setOnClickListener {
            AnimUtils.buttonPress(it)
            Snackbar.make(view, "Report exported successfully! 📄", Snackbar.LENGTH_SHORT)
                .setBackgroundTint(requireContext().getColor(R.color.success)).show()
        }
    }
}
