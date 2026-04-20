package com.grievease.app.adapters

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.R
import com.grievease.app.databinding.ItemNotificationBinding
import com.grievease.app.models.AppNotification
import com.grievease.app.models.NotificationType
import com.grievease.app.utils.AnimUtils

class NotificationAdapter(
    private val notifications: List<AppNotification>,
    private val onClick: (AppNotification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        val ctx = holder.binding.root.context

        with(holder.binding) {
            tvTitle.text = notification.title
            tvBody.text = notification.body
            tvTime.text = notification.timestamp

            // Icon based on type
            tvIcon.text = when (notification.type) {
                NotificationType.STATUS_UPDATE -> "🔄"
                NotificationType.MESSAGE -> "💬"
                NotificationType.ANNOUNCEMENT -> "📢"
                NotificationType.GENERAL -> "🔔"
            }

            // Icon background color
            val iconBgDrawable = GradientDrawable().apply {
                cornerRadius = 20f * ctx.resources.displayMetrics.density
            }
            when (notification.type) {
                NotificationType.STATUS_UPDATE -> {
                    iconBgDrawable.setColor(ContextCompat.getColor(ctx, R.color.primary_light))
                }
                NotificationType.MESSAGE -> {
                    iconBgDrawable.setColor(ContextCompat.getColor(ctx, R.color.success_light))
                }
                NotificationType.ANNOUNCEMENT, NotificationType.GENERAL -> {
                    iconBgDrawable.setColor(ContextCompat.getColor(ctx, R.color.accent_coral_light))
                }
            }
            iconBg.background = iconBgDrawable

            // Unread indicator
            unreadDot.visibility = if (!notification.isRead) View.VISIBLE else View.GONE

            // Bold title for unread
            tvTitle.setTypeface(
                tvTitle.typeface,
                if (!notification.isRead) Typeface.BOLD else Typeface.NORMAL
            )

            root.setOnClickListener {
                AnimUtils.buttonPress(it)
                onClick(notification)
            }

            AnimUtils.slideUp(root, delay = position * 50L)
        }
    }

    override fun getItemCount() = notifications.size
}
