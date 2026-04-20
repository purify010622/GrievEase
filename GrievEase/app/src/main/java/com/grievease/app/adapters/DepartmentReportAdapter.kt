package com.grievease.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.databinding.ItemDepartmentReportBinding
import com.grievease.app.models.Department
import com.grievease.app.utils.AnimUtils

class DepartmentReportAdapter(
    private val departments: List<Department>
) : RecyclerView.Adapter<DepartmentReportAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemDepartmentReportBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDepartmentReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dept = departments[position]
        
        with(holder.binding) {
            tvDeptName.text = dept.name
            tvDeptTotal.text = dept.totalComplaints.toString()
            tvDeptResolved.text = dept.resolvedComplaints.toString()
            tvDeptPending.text = dept.pendingComplaints.toString()
            
            val rate = if (dept.totalComplaints > 0) {
                (dept.resolvedComplaints.toFloat() / dept.totalComplaints * 100).toInt()
            } else 0
            
            tvResolutionRate.text = "$rate%"
            
            if (rate < 60) {
                tvResolutionRate.setTextColor(ContextCompat.getColor(root.context, R.color.warning))
            } else {
                tvResolutionRate.setTextColor(ContextCompat.getColor(root.context, R.color.success))
            }

            AnimUtils.slideUp(root, delay = position * 80L)
        }
    }

    override fun getItemCount() = departments.size
}
