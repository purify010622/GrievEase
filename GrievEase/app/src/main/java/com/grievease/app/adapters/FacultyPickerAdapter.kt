package com.grievease.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemUserManagementBinding
import com.grievease.app.network.UserDto

class FacultyPickerAdapter(
    private val faculty: List<UserDto>,
    private val onPick: (UserDto) -> Unit
) : RecyclerView.Adapter<FacultyPickerAdapter.VH>() {

    inner class VH(val b: ItemUserManagementBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemUserManagementBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = faculty.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = faculty[position]
        holder.b.tvName.text     = u.name ?: "Faculty"
        holder.b.tvIdentity.text = u.email ?: ""
        holder.b.tvDetails.text  = u.designation ?: u.department ?: "Faculty"
        holder.b.tvInitial.text  = (u.name ?: "F").take(1)
        holder.b.tvStatusBadge.visibility = android.view.View.GONE
        holder.b.btnOptions.visibility = android.view.View.GONE
        holder.itemView.setOnClickListener { onPick(u) }
    }
}
