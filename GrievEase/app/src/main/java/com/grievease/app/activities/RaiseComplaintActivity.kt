package com.grievease.app.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.utils.AnimUtils
import com.grievease.app.utils.FileUploadHelper
import com.grievease.app.viewmodels.RaiseComplaintViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class RaiseComplaintActivity : AppCompatActivity() {

    private var currentStep = 0
    private var selectedCategory = ""
    private var selectedPriority = "medium"
    private val attachmentUris = mutableListOf<Uri>()
    private val attachmentParts = mutableListOf<MultipartBody.Part>()

    private val viewModel: RaiseComplaintViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    // Sub-category options per category
    private val subCategoryMap = mapOf(
        "academic" to listOf(
            "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8",
            "Marks Discrepancy", "Attendance", "Result", "Other Academic"
        ),
        "faculty" to listOf(
            "Evaluation", "Attendance Marking", "Behaviour",
            "Teaching Quality", "Bias/Favouritism", "Other Faculty Issue"
        ),
        "infrastructure" to listOf(
            "Classroom", "Laboratory", "Library", "Canteen",
            "Hostel", "Wi-Fi / Network", "Washroom", "Parking",
            "Sports Facility", "Other Infrastructure"
        ),
        "general" to listOf(
            "Administrative Delay", "Fee / Payment", "Scholarship",
            "Bus / Transport", "Placement Cell", "Other General"
        )
    )

    // File picker
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            if (attachmentUris.size < 3) {
                attachmentUris.add(uri)
                FileUploadHelper.uriToMultipart(this, uri, "files")?.let { attachmentParts.add(it) }
            }
        }
        updateAttachmentCount()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_complaint)

        setupToolbar()
        setupCategorySelection()
        setupDetailsStep()
        setupNavigation()
        observeSubmitState()
    }

    private fun setupToolbar() {
        findViewById<android.widget.ImageButton>(R.id.btnBack)?.setOnClickListener {
            if (currentStep > 0) { currentStep--; showStep(currentStep) }
            else { finish(); overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right) }
        }
    }

    private fun setupCategorySelection() {
        val categories = mapOf(
            R.id.cardAcademic        to "academic",
            R.id.cardInfrastructure  to "infrastructure",
            R.id.cardFaculty         to "faculty",
            R.id.cardGeneral         to "general"
        )
        categories.forEach { (cardId, category) ->
            findViewById<View>(cardId)?.setOnClickListener {
                AnimUtils.buttonPress(it)
                selectedCategory = category
                populateSubCategoryDropdown(category)
                currentStep = 1
                showStep(1)
            }
        }
    }

    /** Populates the sub-category dropdown with options relevant to the selected category. */
    private fun populateSubCategoryDropdown(category: String) {
        val items = subCategoryMap[category] ?: emptyList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        val actv = findViewById<AutoCompleteTextView>(R.id.actvSubCategory)
        actv?.setAdapter(adapter)
        actv?.setText("", false) // clear any previous selection
        actv?.setOnClickListener {
            actv.showDropDown()
        }
        actv?.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) actv.showDropDown()
        }
    }

    private fun setupDetailsStep() {
        // Priority chips
        val priorityMap = mapOf(R.id.chipLow to "low", R.id.chipMedium to "medium", R.id.chipHigh to "high")
        priorityMap.forEach { entry ->
            val (chipId, priority) = entry
            findViewById<com.google.android.material.chip.Chip>(chipId)?.setOnClickListener {
                selectedPriority = priority
            }
        }
        // Attachment button
        findViewById<View>(R.id.btnAddAttachment)?.setOnClickListener {
            filePickerLauncher.launch("*/*")
        }
    }

    private fun setupNavigation() {
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnNext)?.setOnClickListener {
            AnimUtils.buttonPress(it)
            if (currentStep < 2) { currentStep++; showStep(currentStep) }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSubmit)?.setOnClickListener {
            AnimUtils.buttonPress(it)
            submitComplaint()
        }
    }

    private fun submitComplaint() {
        val title       = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTitle)?.text.toString().trim()
        val description = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)?.text.toString().trim()
        val subCategory = (findViewById<AutoCompleteTextView>(R.id.actvSubCategory))?.text.toString().trim().ifEmpty { null }

        if (title.isEmpty() || description.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), "Please fill in title and description", Snackbar.LENGTH_SHORT).show()
            return
        }

        viewModel.submitComplaint(title, description, selectedCategory, subCategory, selectedPriority, null)
    }

    private fun observeSubmitState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.submitState.collect { state ->
                    val btnSubmit = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSubmit)
                    when (state) {
                        is UiState.Loading -> {
                            btnSubmit?.isEnabled = false
                            btnSubmit?.text = "Submitting..."
                        }
                        is UiState.Success -> {
                            val complaint = state.data
                            // Upload attachments if any
                            if (attachmentParts.isNotEmpty()) {
                                viewModel.uploadAttachments(complaint.id, attachmentParts)
                            }
                            val intent = Intent(this@RaiseComplaintActivity, ComplaintSuccessActivity::class.java)
                            intent.putExtra("complaint_id", complaint.id)
                            startActivity(intent)
                            finish()
                        }
                        is UiState.Error -> {
                            btnSubmit?.isEnabled = true
                            btnSubmit?.text = "Submit Complaint"
                            Snackbar.make(
                                findViewById(android.R.id.content),
                                state.message,
                                Snackbar.LENGTH_LONG
                            ).setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        is UiState.Unauthorized -> {
                            finish()
                        }
                        else -> {
                            btnSubmit?.isEnabled = true
                            btnSubmit?.text = "Submit Complaint"
                        }
                    }
                }
            }
        }
    }

    private fun showStep(step: Int) {
        listOf(
            R.id.step1Category to (step == 0),
            R.id.step2Details  to (step == 1),
            R.id.step3Review   to (step == 2)
        ).forEach { (id, visible) ->
            findViewById<View>(id)?.visibility = if (visible) View.VISIBLE else View.GONE
        }
        updateStepIndicator(step)

        // On step 3: populate review card
        if (step == 2) populateReview()
    }

    private fun populateReview() {
        val title       = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTitle)?.text.toString()
        val description = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)?.text.toString()
        findViewById<android.widget.TextView>(R.id.tvReviewTitle)?.text        = title
        findViewById<android.widget.TextView>(R.id.tvReviewDesc)?.text         = description
        findViewById<android.widget.TextView>(R.id.tvReviewCategory)?.text     = selectedCategory.replaceFirstChar { it.uppercase() }
        findViewById<android.widget.TextView>(R.id.tvReviewPriority)?.text     = selectedPriority.replaceFirstChar { it.uppercase() }
        findViewById<android.widget.TextView>(R.id.tvReviewAttachments)?.text  = if (attachmentUris.isEmpty()) "None" else "${attachmentUris.size} file(s)"
    }

    private fun updateAttachmentCount() {
        val count = attachmentUris.size
        findViewById<android.widget.TextView>(R.id.tvAttachmentCount)?.text =
            if (count == 0) "No files attached" else "$count file(s) attached"
    }

    private fun updateStepIndicator(step: Int) {
        listOf(R.id.indicator1, R.id.indicator2, R.id.indicator3).forEachIndexed { index, id ->
            val view = findViewById<View>(id) ?: return@forEachIndexed
            view.setBackgroundColor(
                if (index <= step) getColor(R.color.primary) else getColor(R.color.divider)
            )
        }
    }
}
