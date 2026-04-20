package com.grievease.app.activities

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.databinding.ActivityComplaintDetailBinding
import com.grievease.app.network.ComplaintDto
import com.grievease.app.network.TimelineNodeDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.ComplaintDetailViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class ComplaintDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailBinding

    private val viewModel: ComplaintDetailViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val complaintId = intent.getStringExtra("complaint_id") ?: run { finish(); return }

        setupToolbar()
        observeDetail()
        viewModel.loadDetail(complaintId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun observeDetail() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.detail.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.shimmerDetail?.startShimmer()
                            binding.shimmerDetail?.visibility = View.VISIBLE
                            binding.scrollContent?.visibility = View.GONE
                        }
                        is UiState.Success -> {
                            binding.shimmerDetail?.stopShimmer()
                            binding.shimmerDetail?.visibility = View.GONE
                            binding.scrollContent?.visibility = View.VISIBLE
                            populateComplaint(state.data)
                            buildTimeline(state.data)
                            animateEntry()
                        }
                        is UiState.Error -> {
                            binding.shimmerDetail?.stopShimmer()
                            binding.shimmerDetail?.visibility = View.GONE
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        is UiState.Unauthorized -> {
                            startActivity(Intent(this@ComplaintDetailActivity, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            })
                            finish()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun populateComplaint(c: ComplaintDto) {
        binding.tvComplaintId.text = "#${c.id.takeLast(8).uppercase()}"
        binding.tvTitle.text       = c.title
        binding.tvDescription.text = c.description
        binding.tvDate.text        = c.createdAt.take(10)
        binding.tvCategory.text    = categoryEmoji(c.category)
        binding.tvPriority.text    = priorityLabel(c.priority)

        binding.tvPriority.setTextColor(ContextCompat.getColor(this, when (c.priority) {
            "high"   -> R.color.danger
            "medium" -> R.color.warning
            else     -> R.color.success
        }))

        // Status badge
        val statusText = c.status.replace("_", " ").replaceFirstChar { it.uppercase() }
        binding.tvStatusBadge.text = statusText
        val (bgColor, fgColor, stripeColor) = when (c.status) {
            "pending"     -> Triple(R.color.warning_light,          R.color.warning, R.color.warning)
            "in_progress" -> Triple(R.color.status_inprogress_bg,   R.color.primary, R.color.primary)
            else          -> Triple(R.color.success_light,          R.color.success, R.color.success)
        }
        val statusBg = GradientDrawable().apply {
            cornerRadius = 20f * resources.displayMetrics.density
            setColor(ContextCompat.getColor(this@ComplaintDetailActivity, bgColor))
        }
        binding.tvStatusBadge.background = statusBg
        binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, fgColor))
        binding.statusStripe.setBackgroundColor(ContextCompat.getColor(this, stripeColor))

        // Admin remarks
        if (!c.adminRemarks.isNullOrEmpty()) {
            binding.cardRemarks.visibility = View.VISIBLE
            binding.tvRemarks.text = c.adminRemarks
        } else {
            binding.cardRemarks.visibility = View.GONE
        }

        // Assigned faculty
        val assigned = c.assignedTo
        if (assigned != null) {
            binding.cardAssigned.visibility = View.VISIBLE
            binding.tvAssignedName.text    = assigned.name ?: "Faculty"
            binding.tvAssignedInitial.text = (assigned.name ?: "F").take(1)
            binding.tvAssignedDept.text    = assigned.department ?: "Department"

            binding.btnChat.setOnClickListener {
                AnimUtils.buttonPress(it)
                val intent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("complaint_id", c.id)
                    putExtra("complaint_title", c.title)
                }
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }
        } else {
            binding.cardAssigned.visibility = View.GONE
        }

        // Resolution notes
        if (!c.resolutionNotes.isNullOrEmpty()) {
            binding.cardResolution?.visibility = View.VISIBLE
            binding.tvResolutionNotes?.text = c.resolutionNotes
        }
    }

    private fun buildTimeline(c: ComplaintDto) {
        binding.timelineContainer.removeAllViews()
        val timeline = c.timeline ?: return

        timeline.forEachIndexed { index, node ->
            val nodeView = LayoutInflater.from(this)
                .inflate(R.layout.item_timeline_node, binding.timelineContainer, false)

            nodeView.findViewById<TextView>(R.id.tvNodeTitle).text = node.title
            nodeView.findViewById<TextView>(R.id.tvNodeDesc).text  = node.description ?: ""
            nodeView.findViewById<TextView>(R.id.tvNodeDate).text  = node.date?.take(10) ?: ""

            val dot  = nodeView.findViewById<View>(R.id.dot)
            val line = nodeView.findViewById<View>(R.id.line)

            val dotDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setSize(14.dpToPx(), 14.dpToPx())
            }
            when {
                node.isCurrent == true -> {
                    dotDrawable.setColor(ContextCompat.getColor(this, R.color.primary))
                    nodeView.findViewById<TextView>(R.id.tvNodeTitle)
                        .setTextColor(ContextCompat.getColor(this, R.color.primary))
                    AnimUtils.pulseAnimation(dot, 1.4f, 1500)
                }
                node.isCompleted == true -> {
                    dotDrawable.setColor(ContextCompat.getColor(this, R.color.success))
                }
                else -> {
                    dotDrawable.setColor(ContextCompat.getColor(this, R.color.divider))
                    nodeView.findViewById<TextView>(R.id.tvNodeTitle)
                        .setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
                    nodeView.findViewById<TextView>(R.id.tvNodeDesc)
                        .setTextColor(ContextCompat.getColor(this, R.color.divider))
                }
            }
            dot.background = dotDrawable

            if (node.isCompleted == true) {
                line.setBackgroundColor(ContextCompat.getColor(this, R.color.success))
            }
            if (index == timeline.size - 1) line.visibility = View.INVISIBLE

            binding.timelineContainer.addView(nodeView)
        }
    }

    private fun animateEntry() {
        Handler(Looper.getMainLooper()).postDelayed({
            AnimUtils.slideUp(binding.cardStatus, delay = 0)
            for (i in 0 until binding.timelineContainer.childCount) {
                AnimUtils.slideUp(binding.timelineContainer.getChildAt(i), delay = (i + 1) * 100L)
            }
        }, 200)
    }

    private fun categoryEmoji(cat: String) = when (cat) {
        "academic"       -> "📚 Academic"
        "infrastructure" -> "🏫 Infrastructure"
        "faculty"        -> "👨‍🏫 Faculty"
        "general"        -> "🌐 General"
        "hr_issue"       -> "👔 HR Issue"
        "salary_payroll" -> "💰 Salary/Payroll"
        else             -> "📋 ${cat.replaceFirstChar { it.uppercase() }}"
    }

    private fun priorityLabel(p: String) = when (p) {
        "high"   -> "🔴 High"
        "medium" -> "🟡 Medium"
        else     -> "🟢 Low"
    }

    private fun Int.dpToPx() = (this * resources.displayMetrics.density).toInt()
}
