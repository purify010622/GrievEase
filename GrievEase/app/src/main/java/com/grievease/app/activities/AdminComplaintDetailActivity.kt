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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.adapters.FacultyPickerAdapter
import com.grievease.app.databinding.ActivityComplaintDetailBinding
import com.grievease.app.network.ComplaintDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.AdminComplaintsViewModel
import com.grievease.app.viewmodels.ComplaintDetailViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class AdminComplaintDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailBinding
    private lateinit var complaintId: String

    private val detailVm: ComplaintDetailViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }
    private val adminVm: AdminComplaintsViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        complaintId = intent.getStringExtra("complaint_id") ?: run { finish(); return }

        setupToolbar()
        observeDetail()
        observeAction()

        detailVm.loadDetail(complaintId)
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
                detailVm.detail.collect { state ->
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
                            populateDetail(state.data)
                            buildTimeline(state.data)
                            showAdminActions(state.data)
                            animateEntry()
                        }
                        is UiState.Error -> {
                            binding.shimmerDetail?.stopShimmer()
                            binding.shimmerDetail?.visibility = View.GONE
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        is UiState.Unauthorized -> {
                            startActivity(Intent(this@AdminComplaintDetailActivity, LoginActivity::class.java).apply {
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

    private fun observeAction() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                detailVm.actionState.collect { state ->
                    val btn = binding.btnAssignFaculty
                    when (state) {
                        is UiState.Loading -> {
                            btn?.isEnabled = false
                            btn?.text = "Processing..."
                        }
                        is UiState.Success -> {
                            btn?.isEnabled = true
                            btn?.text = "Assign Faculty"
                            Snackbar.make(binding.root, "✅ Action successful!", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(getColor(R.color.success)).show()
                            AnimUtils.scaleIn(binding.cardStatus, delay = 0)
                            detailVm.loadDetail(complaintId) // refresh
                        }
                        is UiState.Error -> {
                            btn?.isEnabled = true
                            btn?.text = "Assign Faculty"
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        else -> {
                            btn?.isEnabled = true
                            btn?.text = "Assign Faculty"
                        }
                    }
                }
            }
        }
    }

    private fun populateDetail(c: ComplaintDto) {
        binding.tvComplaintId.text  = "#${c.id.takeLast(8).uppercase()}"
        binding.tvTitle.text        = c.title
        binding.tvDescription.text  = c.description
        binding.tvDate.text         = c.createdAt.take(10)
        binding.tvCategory.text     = categoryLabel(c.category)
        binding.tvPriority.text     = priorityLabel(c.priority)
        binding.tvPriority.setTextColor(ContextCompat.getColor(this, when (c.priority) {
            "high"   -> R.color.danger
            "medium" -> R.color.warning
            else     -> R.color.success
        }))

        val (bg, fg, stripe) = statusColors(c.status)
        val bgDraw = GradientDrawable().apply {
            cornerRadius = 20f * resources.displayMetrics.density
            setColor(ContextCompat.getColor(this@AdminComplaintDetailActivity, bg))
        }
        binding.tvStatusBadge.text       = c.status.replace("_", " ").replaceFirstChar { it.uppercase() }
        binding.tvStatusBadge.background  = bgDraw
        binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, fg))
        binding.statusStripe.setBackgroundColor(ContextCompat.getColor(this, stripe))

        if (!c.adminRemarks.isNullOrEmpty()) {
            binding.cardRemarks.visibility = View.VISIBLE
            binding.tvRemarks.text = c.adminRemarks
        } else binding.cardRemarks.visibility = View.GONE

        c.assignedTo?.let { fac ->
            binding.cardAssigned.visibility = View.VISIBLE
            binding.tvAssignedName.text    = fac.name ?: "Faculty"
            binding.tvAssignedInitial.text = (fac.name ?: "F").take(1)
            binding.tvAssignedDept.text    = "${fac.designation ?: ""} · ${fac.department ?: ""}"
        } ?: run { binding.cardAssigned.visibility = View.GONE }

        c.student?.let { stu ->
            binding.tvStudentName?.text   = stu.name ?: ""
            binding.tvStudentRoll?.text   = stu.rollNo ?: ""
            binding.tvStudentBranch?.text = stu.branch ?: ""
        }
    }

    private fun showAdminActions(c: ComplaintDto) {
        binding.cardAdminActions?.visibility = View.VISIBLE

        // Assign Faculty button
        binding.btnAssignFaculty?.setOnClickListener {
            showFacultyPickerSheet(c)
        }

        // Escalate toggle
        binding.switchEscalate?.apply {
            isChecked = c.isEscalated == true
            setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) detailVm.escalate(c.id)
            }
        }

        // Close complaint
        binding.btnClose?.setOnClickListener {
            detailVm.updateStatus(c.id, "resolved", "Closed by Admin")
        }

        // Chat
        binding.btnChat?.setOnClickListener {
            AnimUtils.buttonPress(it)
            startActivity(Intent(this, ChatActivity::class.java).apply {
                putExtra("complaint_id", c.id)
                putExtra("complaint_title", c.title)
            })
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun showFacultyPickerSheet(c: ComplaintDto) {
        val sheet = BottomSheetDialog(this, R.style.Theme_GrievEase_BottomSheet)
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_faculty_picker, null)
        sheet.setContentView(sheetView)

        val rv = sheetView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvFaculty)
        rv?.layoutManager = LinearLayoutManager(this)

        // Pre-load faculty from AdminComplaintsViewModel unassigned list (or load separately)
        lifecycleScope.launch {
            adminVm.loadUnassigned()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                adminVm.unassigned.collect { state ->
                    if (state is UiState.Success) { /* not faculty — use user API */ }
                }
            }
        }

        // Alternatively: since we don't have a separate faculty StateFlow here,
        // we show a simple note (full implementation would use UserManagementViewModel.faculty)
        sheetView.findViewById<TextView>(R.id.tvFacultyNote)?.text =
            "Tap a faculty member to assign complaint #${c.id.takeLast(8)}"

        sheet.show()
    }

    private fun buildTimeline(c: ComplaintDto) {
        binding.timelineContainer.removeAllViews()
        c.timeline?.forEachIndexed { index, node ->
            val nodeView = LayoutInflater.from(this)
                .inflate(R.layout.item_timeline_node, binding.timelineContainer, false)
            nodeView.findViewById<TextView>(R.id.tvNodeTitle).text = node.title
            nodeView.findViewById<TextView>(R.id.tvNodeDesc).text  = node.description ?: ""
            nodeView.findViewById<TextView>(R.id.tvNodeDate).text  = node.date?.take(10) ?: ""
            val dot  = nodeView.findViewById<View>(R.id.dot)
            val line = nodeView.findViewById<View>(R.id.line)
            val dotBg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setSize(14.dpToPx(), 14.dpToPx())
                when {
                    node.isCurrent == true  -> { setColor(ContextCompat.getColor(this@AdminComplaintDetailActivity, R.color.primary)); AnimUtils.pulseAnimation(dot, 1.4f, 1500) }
                    node.isCompleted == true -> setColor(ContextCompat.getColor(this@AdminComplaintDetailActivity, R.color.success))
                    else -> setColor(ContextCompat.getColor(this@AdminComplaintDetailActivity, R.color.divider))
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

    private fun statusColors(s: String) = when (s) {
        "pending"     -> Triple(R.color.warning_light, R.color.warning, R.color.warning)
        "in_progress" -> Triple(R.color.status_inprogress_bg, R.color.primary, R.color.primary)
        else          -> Triple(R.color.success_light, R.color.success, R.color.success)
    }

    private fun categoryLabel(cat: String) = when (cat) {
        "academic"       -> "📚 Academic"
        "infrastructure" -> "🏫 Infrastructure"
        "faculty"        -> "👨‍🏫 Faculty"
        else             -> "🌐 General"
    }

    private fun priorityLabel(p: String) = when (p) {
        "high"   -> "🔴 High"
        "medium" -> "🟡 Medium"
        else     -> "🟢 Low"
    }

    private fun Int.dpToPx() = (this * resources.displayMetrics.density).toInt()
}
