package com.grievease.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemAnnouncementBinding
import com.grievease.app.network.AnnouncementDto
import com.grievease.app.utils.AnimUtils

class AnnouncementAdapter(
    private val announcements: List<AnnouncementDto>
) : RecyclerView.Adapter<AnnouncementAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAnnouncementBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ann = announcements[position]

        with(holder.binding) {
            tvTitle.text   = ann.title
            tvMessage.text = ann.message
            tvDate.text    = ann.sentDate.take(10)

            AnimUtils.slideUp(root, delay = position * 80L)
        }
    }

    override fun getItemCount() = announcements.size
}
