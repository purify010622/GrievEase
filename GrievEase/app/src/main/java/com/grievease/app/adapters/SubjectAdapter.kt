package com.grievease.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemSubjectBinding
import com.grievease.app.models.Subject
import com.grievease.app.models.SubjectType
import com.grievease.app.utils.AnimUtils

class SubjectAdapter(
    private val subjects: List<Subject>,
    private val onClick: (Subject) -> Unit
) : RecyclerView.Adapter<SubjectAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSubjectBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]
        with(holder.binding) {
            tvSubjectName.text = subject.name
            tvSubjectCode.text = "${subject.code} • ${subject.facultyName}"
            tvType.text = when (subject.type) {
                SubjectType.CORE -> "Core"
                SubjectType.ELECTIVE -> "Elective"
                SubjectType.LAB -> "Lab"
            }
            tvCredits.text = "${subject.credits} Credits"

            try {
                colorStripe.setBackgroundColor(Color.parseColor(subject.color))
            } catch (_: Exception) {}

            root.setOnClickListener {
                AnimUtils.buttonPress(it)
                onClick(subject)
            }

            AnimUtils.slideUp(root, delay = position * 60L)
        }
    }

    override fun getItemCount() = subjects.size
}
