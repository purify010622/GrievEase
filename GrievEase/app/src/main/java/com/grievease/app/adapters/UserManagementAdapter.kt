package com.grievease.app.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.databinding.ItemUserManagementBinding
import com.grievease.app.models.User
import com.grievease.app.models.UserRole
import com.grievease.app.utils.AnimUtils

class UserManagementAdapter(
    private var users: List<User>,
    private val onOptionsClick: (User, View) -> Unit
) : RecyclerView.Adapter<UserManagementAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemUserManagementBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUserManagementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        val ctx = holder.binding.root.context

        with(holder.binding) {
            tvName.text = user.name
            tvInitial.text = user.name.take(1).uppercase()

            if (user.role == UserRole.STUDENT) {
                tvIdentity.text = user.rollNo ?: "No Roll No"
                tvDetails.text = "${user.branch} • Sem ${user.semester ?: "-"}"
            } else {
                tvIdentity.text = user.employeeId ?: "No Emp ID"
                tvDetails.text = "${user.designation} • ${user.department}"
            }

            // Status Badge
            val badgeBg = GradientDrawable().apply { cornerRadius = 20f * ctx.resources.displayMetrics.density }
            if (user.isActive) {
                badgeBg.setColor(ContextCompat.getColor(ctx, R.color.success_light))
                tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.success))
                tvStatusBadge.text = "Active"
                
                val avatarBg = GradientDrawable().apply { 
                    shape = GradientDrawable.OVAL
                    setColor(ContextCompat.getColor(ctx, R.color.primary)) 
                }
                avatarContainer.background = avatarBg
            } else {
                badgeBg.setColor(ContextCompat.getColor(ctx, R.color.warning_light))
                tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.warning))
                tvStatusBadge.text = "Pending"
                
                val avatarBg = GradientDrawable().apply { 
                    shape = GradientDrawable.OVAL
                    setColor(ContextCompat.getColor(ctx, R.color.warning)) 
                }
                avatarContainer.background = avatarBg
            }
            tvStatusBadge.background = badgeBg

            btnOptions.setOnClickListener {
                AnimUtils.buttonPress(it)
                onOptionsClick(user, it)
            }

            AnimUtils.slideUp(root, delay = position * 50L)
        }
    }

    override fun getItemCount() = users.size

    fun updateData(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
