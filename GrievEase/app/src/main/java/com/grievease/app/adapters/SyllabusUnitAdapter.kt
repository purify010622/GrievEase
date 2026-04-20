package com.grievease.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemSyllabusUnitBinding
import com.grievease.app.models.SyllabusUnit
import com.grievease.app.utils.AnimUtils

class SyllabusUnitAdapter(
    private val units: List<SyllabusUnit>
) : RecyclerView.Adapter<SyllabusUnitAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSyllabusUnitBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSyllabusUnitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val unit = units[position]
        
        with(holder.binding) {
            tvUnitNumber.text = "Unit ${position + 1}"
            tvUnitTitle.text = unit.title
            tvHours.text = "${unit.hours} Hours"
            tvTopics.text = unit.topics

            AnimUtils.slideUp(root, delay = position * 80L)
        }
    }

    override fun getItemCount() = units.size
}
