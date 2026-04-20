package com.grievease.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.databinding.ItemSubjectMarkBinding
import com.grievease.app.models.Subject
import com.grievease.app.utils.AnimUtils

class SubjectMarkAdapter(
    private val subjects: List<Subject>
) : RecyclerView.Adapter<SubjectMarkAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSubjectMarkBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectMarkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]
        with(holder.binding) {
            tvSubjectName.text = subject.name
            tvMarksChip.text = "${subject.internalMarks}/${subject.internalTotal}"

            val percentage = (subject.internalMarks.toFloat() / subject.internalTotal * 100).toInt()
            progressMarks.progress = percentage

            try {
                progressMarks.setIndicatorColor(Color.parseColor(subject.color))
            } catch (_: Exception) { }

            tvAttendance.text = "Attendance: ${subject.attendance.toInt()}%"

            // Animate progress on bind
            progressMarks.progress = 0
            AnimUtils.animateProgress(0, percentage) { progressMarks.progress = it }

            // Entry animation
            AnimUtils.scaleIn(root, delay = position * 80L)
        }
    }

    override fun getItemCount() = subjects.size
}
