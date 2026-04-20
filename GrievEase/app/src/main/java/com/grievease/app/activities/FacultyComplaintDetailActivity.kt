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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.databinding.ActivityComplaintDetailBinding
import com.grievease.app.network.ComplaintDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.ComplaintDetailViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class FacultyComplaintDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailBinding
    private lateinit var complaintId: String
    private var currentStatus: String = "pending"

    private val viewModel: ComplaintDetailViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        complaintId = intent.getStringExtra("complaint_id") ?: run { finish(); return }

        setupToolbar()
        observeDetail()
        observeActionState()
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
                            populateFromDto(state.data)
                            buildTimelineFromDto(state.data)
                            showFacultyStatusSection(state.data)
                            animateEntry()
                        }
                        is UiState.Error -> {
                            binding.shimmerDetail?.stopShimmer()
                            binding.shimmerDetail?.visibility = View.GONE
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        is UiState.Unauthorized -> navigateToLogin()
                        else -> {}
                    }
                }
            }
        }
    }

    private fun observeActionState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.actionState.collect { state ->
                    val btn = binding.btnUpdateStatus
                    when (state) {
                        is UiState.Loading -> {
                            btn?.isEnabled = false
                            btn?.text = "Updating..."
                        }
                        is UiState.Success -> {
                            btn?.isEnabled = true
                            btn?.text = "Update Status"
                            Snackbar.make(binding.root, "✅ Status updated successfully!", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(getColor(R.color.success)).show()
                            // Animate status header
                            AnimUtils.scaleIn(binding.cardStatus, delay = 0)
                            viewModel.loadDetail(complaintId) // refresh
                        }
                        is UiState.Error -> {
                            btn?.isEnabled = true
                            btn?.text = "Update Status"
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        else -> {
                            btn?.isEnabled = true
                            btn?.text = "Update Status"
                        }
                    }
                }
            }
        }
    }

    private fun populateFromDto(c: ComplaintDto) {
        currentStatus = c.status
        binding.tvComplaintId.text  = "#${c.id.takeLast(8).uppercase()}"
        binding.tvTitle.text        = c.title
        binding.tvDescription.text  = c.description
        binding.tvDate.text         = c.createdAt.take(10)
        binding.tvCategory.text     = categoryLabel(c.category)
        binding.tvPriority.text     = priorityLabel(c.priority)

        val (bg, fg, stripe) = statusColors(c.status)
        val bgDrawable = GradientDrawable().apply {
            cornerRadius = 20f * resources.displayMetrics.density
            setColor(ContextCompat.getColor(this@FacultyComplaintDetailActivity, bg))
        }
        binding.tvStatusBadge.text       = c.status.replace("_", " ").replaceFirstChar { it.uppercase() }
        binding.tvStatusBadge.background = bgDrawable
        binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, fg))
        binding.statusStripe.setBackgroundColor(ContextCompat.getColor(this, stripe))

        if (!c.adminRemarks.isNullOrEmpty()) {
            binding.cardRemarks.visibility = View.VISIBLE
            binding.tvRemarks.text = c.adminRemarks
        } else binding.cardRemarks.visibility = View.GONE

        // Student info
        c.student?.let { student ->
            binding.cardAssigned?.visibility = View.VISIBLE
            binding.tvAssignedName?.text    = student.name ?: "Student"
            binding.tvAssignedInitial?.text = (student.name ?: "S").take(1)
            binding.tvAssignedDept?.text    = "${student.rollNo ?: ""} · ${student.branch ?: ""}"
        }

        // Chat button to student
        binding.btnChat?.setOnClickListener {
            AnimUtils.buttonPress(it)
            startActivity(Intent(this, ChatActivity::class.java).apply {
                putExtra("complaint_id", c.id)
                putExtra("complaint_title", c.title)
            })
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun showFacultyStatusSection(c: ComplaintDto) {
        binding.cardFacultyActions?.visibility = View.VISIBLE

        binding.btnUpdateStatus?.setOnClickListener {
            showStatusUpdateSheet(c)
        }
    }

    private fun showStatusUpdateSheet(c: ComplaintDto) {
        val sheet = BottomSheetDialog(this, R.style.Theme_GrievEase_BottomSheet)
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_update_status, null)
        sheet.setContentView(sheetView)

        val etNotes      = sheetView.findViewById<TextInputEditText>(R.id.etResolutionNotes)
        val etInternal   = sheetView.findViewById<TextInputEditText>(R.id.etInternalRemarks)
        val btnInProgress = sheetView.findViewById<MaterialButton>(R.id.btnMarkInProgress)
        val btnResolved   = sheetView.findViewById<MaterialButton>(R.id.btnMarkResolved)

        btnInProgress?.setOnClickListener {
            val notes    = etNotes?.text.toString().trim()
            val internal = etInternal?.text.toString().trim()
            viewModel.updateStatus(c.id, "in_progress", notes.ifEmpty { null })
            sheet.dismiss()
        }

        btnResolved?.setOnClickListener {
            val notes    = etNotes?.text.toString().trim()
            val internal = etInternal?.text.toString().trim()
            if (notes.isEmpty()) {
                etNotes?.setError("Resolution notes required")
                return@setOnClickListener
            }
            viewModel.updateStatus(c.id, "resolved", notes)
            sheet.dismiss()
        }

        sheet.show()
    }

    private fun buildTimelineFromDto(c: ComplaintDto) {
        binding.timelineContainer.removeAllViews()
        c.timeline?.forEachIndexed { index, node ->
            val nodeView = LayoutInflater.from(this)
                .inflate(R.layout.item_timeline_node, binding.timelineContainer, false)
            nodeView.findViewById<TextView>(R.id.tvNodeTitle).text = node.title
            nodeView.findViewById<TextView>(R.id.tvNodeDesc).text  = node.description ?: ""
            nodeView.findViewById<TextView>(R.id.tvNodeDate).text  = node.date?.take(10) ?: ""
            val dot = nodeView.findViewById<View>(R.id.dot)
            val line = nodeView.findViewById<View>(R.id.line)
            val dotBg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setSize(14.dpToPx(), 14.dpToPx())
                when {
                    node.isCurrent == true ->  { setColor(ContextCompat.getColor(this@FacultyComplaintDetailActivity, R.color.primary)); AnimUtils.pulseAnimation(dot, 1.4f, 1500) }
                    node.isCompleted == true -> setColor(ContextCompat.getColor(this@FacultyComplaintDetailActivity, R.color.success))
                    else -> setColor(ContextCompat.getColor(this@FacultyComplaintDetailActivity, R.color.divider))
                }
            }
            dot.background = dotBg
            if (node.isCompleted == true) line.setBackgroundColor(ContextCompat.getColor(this, R.color.success))
            if (index == (c.timeline?.size ?: 1) - 1) line.visibility = View.INVISIBLE
            binding.timelineContainer.addView(nodeView)
        }
    }

    private fun animateEntry() {
        Handler(Looper.getMainLooper()).postDelayed({
            AnimUtils.slideUp(binding.cardStatus, delay = 0)
            for (i in 0 until binding.timelineContainer.childCount)
                AnimUtils.slideUp(binding.timelineContainer.getChildAt(i), delay = (i + 1) * 100L)
        }, 200)
    }

    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun statusColors(status: String): Triple<Int, Int, Int> = when (status) {
        "pending"     -> Triple(R.color.warning_light, R.color.warning, R.color.warning)
        "in_progress" -> Triple(R.color.status_inprogress_bg, R.color.primary, R.color.primary)
        else          -> Triple(R.color.success_light, R.color.success, R.color.success)
    }

    private fun categoryLabel(cat: String) = when (cat) {
        "academic"       -> "📚 Academic"
        "infrastructure" -> "🏫 Infrastructure"
        "faculty"        -> "👨‍🏫 Faculty"
        "general"        -> "🌐 General"
        else             -> "📋 Other"
    }

    private fun priorityLabel(p: String) = when (p) {
        "high"   -> "🔴 High"
        "medium" -> "🟡 Medium"
        else     -> "🟢 Low"
    }

    private fun Int.dpToPx() = (this * resources.displayMetrics.density).toInt()
}
