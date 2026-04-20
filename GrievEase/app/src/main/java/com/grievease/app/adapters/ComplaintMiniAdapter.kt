package com.grievease.app.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.databinding.ItemComplaintMiniBinding
import com.grievease.app.models.Complaint
import com.grievease.app.models.ComplaintCategory
import com.grievease.app.models.ComplaintStatus
import com.grievease.app.utils.AnimUtils

class ComplaintMiniAdapter(
    private val complaints: List<Complaint>,
    private val onClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintMiniAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemComplaintMiniBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemComplaintMiniBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val complaint = complaints[position]
        val ctx = holder.binding.root.context

        with(holder.binding) {
            // Category
            tvCategory.text = complaint.category.name.replace("_", " ")
                .lowercase().replaceFirstChar { it.uppercase() }
            tvCategoryIcon.text = when (complaint.category) {
                ComplaintCategory.ACADEMIC -> "📚"
                ComplaintCategory.INFRASTRUCTURE -> "🏫"
                ComplaintCategory.FACULTY -> "👨‍🏫"
                ComplaintCategory.GENERAL -> "🌐"
                else -> "📋"
            }

            // Status badge
            tvStatus.text = when (complaint.status) {
                ComplaintStatus.PENDING -> "Pending"
                ComplaintStatus.IN_PROGRESS -> "In Progress"
                ComplaintStatus.RESOLVED -> "Resolved"
            }

            // Status badge styling
            when (complaint.status) {
                ComplaintStatus.PENDING -> {
                    tvStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_warning_light)
                    tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.warning))
                }
                ComplaintStatus.IN_PROGRESS -> {
                    tvStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_primary_light)
                    tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.primary))
                }
                ComplaintStatus.RESOLVED -> {
                    tvStatus.background = ContextCompat.getDrawable(ctx, R.drawable.bg_pill_success_light)
                    tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.success))
                }
            }

            // Title
            tvTitle.text = complaint.title

            // Bottom info
            tvDate.text = complaint.createdAt.split("T").firstOrNull() ?: complaint.createdAt


            // Click handler
            root.setOnClickListener {
                AnimUtils.buttonPress(it)
                onClick(complaint)
            }

            // Staggered entry animation
            AnimUtils.slideUp(root, delay = position * 60L)
        }
    }

    override fun getItemCount() = complaints.size
}
