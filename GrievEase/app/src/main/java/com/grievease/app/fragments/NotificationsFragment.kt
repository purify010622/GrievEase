package com.grievease.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.grievease.app.R
import com.grievease.app.adapters.NotificationAdapter
import com.grievease.app.databinding.FragmentNotificationsBinding
import com.grievease.app.network.NotificationDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.collectState
import com.grievease.app.utils.vmFactory
import com.grievease.app.viewmodels.NotificationsViewModel

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotificationsViewModel by viewModels { vmFactory }
    private lateinit var adapter: NotificationAdapter
    private var allNotifications: List<NotificationDto> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupFilters()
        setupMarkAllRead()
        observeNotifications()

        viewModel.load()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            AnimUtils.buttonPress(it)
            parentFragmentManager.popBackStack()
        }
    }

    private fun setupFilters() {
        binding.chipFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when {
                checkedIds.contains(R.id.chipStatusUpdates) -> "status_update"
                checkedIds.contains(R.id.chipMessages) -> "message"
                checkedIds.contains(R.id.chipAnnounce) -> "announcement"
                else -> null
            }
            viewModel.load(filter)
        }
    }

    private fun setupMarkAllRead() {
        binding.tvMarkAllRead.setOnClickListener {
            AnimUtils.buttonPress(it)
            viewModel.markAllRead()
        }
    }

    private fun observeNotifications() {
        collectState(viewModel.notifications, emptyView = binding.emptyView) { notifications ->
            allNotifications = notifications
            val mapped = notifications.map {
                com.grievease.app.models.AppNotification(
                    id = it.id,
                    title = it.title ?: "Notification",
                    body = it.body ?: "",
                    timestamp = it.timestamp ?: "Just now",
                    isRead = it.isRead,
                    type = when(it.type) {
                        "status_update" -> com.grievease.app.models.NotificationType.STATUS_UPDATE
                        "message" -> com.grievease.app.models.NotificationType.MESSAGE
                        "announcement" -> com.grievease.app.models.NotificationType.ANNOUNCEMENT
                        else -> com.grievease.app.models.NotificationType.GENERAL
                    },
                    complaintId = it.complaintId
                )
            }
            
            adapter = NotificationAdapter(mapped) { notification ->
                if (notification.complaintId != null) {
                    val intent = Intent(requireContext(), com.grievease.app.activities.ComplaintDetailActivity::class.java)
                    intent.putExtra("complaint_id", notification.complaintId)
                    startActivity(intent)
                    requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                }
                viewModel.markRead(notification.id)
            }
            
            binding.rvNotifications.layoutManager = LinearLayoutManager(requireContext())
            binding.rvNotifications.adapter = adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
