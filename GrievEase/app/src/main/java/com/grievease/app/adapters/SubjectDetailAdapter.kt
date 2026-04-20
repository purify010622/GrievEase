package com.grievease.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemSubjectDetailBinding
import com.grievease.app.models.Subject
import com.grievease.app.utils.AnimUtils

class SubjectDetailAdapter(
    private val subjects: List<Subject>
) : RecyclerView.Adapter<SubjectDetailAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSubjectDetailBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]

        with(holder.binding) {
            tvSubjectName.text = subject.name
            tvCode.text = "${subject.code} • ${subject.credits} Credits"
            tvMarks.text = "${subject.internalMarks}"
            tvInternalMarks.text = "${subject.internalMarks}/${subject.internalTotal}"
            tvAttendance.text = "${subject.attendance.toInt()}%"

            try {
                colorStripe.setBackgroundColor(Color.parseColor(subject.color))
            } catch (_: Exception) {}

            // Animate progress bars
            val internalPct = (subject.internalMarks.toFloat() / subject.internalTotal * 100).toInt()
            progressInternal.progress = 0
            AnimUtils.animateProgress(0, internalPct, 800) { progressInternal.progress = it }

            progressAttendance.progress = 0
            AnimUtils.animateProgress(0, subject.attendance.toInt(), 800) { progressAttendance.progress = it }

            AnimUtils.slideUp(root, delay = position * 80L)
        }
    }

    override fun getItemCount() = subjects.size
}
