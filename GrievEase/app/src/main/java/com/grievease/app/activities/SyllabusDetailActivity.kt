package com.grievease.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.adapters.SyllabusUnitAdapter
import com.grievease.app.databinding.ActivitySyllabusDetailBinding
import com.grievease.app.models.SyllabusUnit
import com.grievease.app.network.SubjectDto
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.SyllabusViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.launch

class SyllabusDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySyllabusDetailBinding
    private val viewModel: SyllabusViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySyllabusDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val subjectId = intent.getStringExtra("EXTRA_SUBJECT_ID") ?: run { finish(); return }

        setupToolbar()
        observeDetail()
        
        viewModel.loadSubjectDetail(subjectId)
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
                viewModel.subjectDetail.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.shimmerSyllabus?.startShimmer()
                            binding.shimmerSyllabus?.visibility = View.VISIBLE
                            binding.contentLayout?.visibility = View.GONE
                        }
                        is UiState.Success -> {
                            binding.shimmerSyllabus?.stopShimmer()
                            binding.shimmerSyllabus?.visibility = View.GONE
                            binding.contentLayout?.visibility = View.VISIBLE
                            populateData(state.data)
                            setupActions(state.data)
                        }
                        is UiState.Error -> {
                            binding.shimmerSyllabus?.stopShimmer()
                            binding.shimmerSyllabus?.visibility = View.GONE
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                                .setBackgroundTint(getColor(R.color.danger)).show()
                        }
                        is UiState.Unauthorized -> {
                            startActivity(Intent(this@SyllabusDetailActivity, LoginActivity::class.java).apply {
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

    private fun populateData(subject: SubjectDto) {
        binding.tvCode.text = subject.code
        binding.tvName.text = subject.name
        binding.tvCredits.text = "${subject.credits} Credits"
        binding.facultyName.text = subject.faculty?.name ?: "TBA"
        
        binding.objectives.text = "This course covers fundamental concepts of ${subject.name}, including theoretical principles and practical applications through modular learning."

        val units = subject.units.map { dto ->
            SyllabusUnit(
                unitNumber = dto.unitNumber,
                title = dto.title,
                topics = dto.topics,
                hours = dto.hours ?: 8
            )
        }

        binding.rvUnits.layoutManager = LinearLayoutManager(this)
        binding.rvUnits.adapter = SyllabusUnitAdapter(units)
    }

    private fun setupActions(subject: SubjectDto) {
        binding.btnDownload.setOnClickListener {
            AnimUtils.buttonPress(it)
            Snackbar.make(binding.root, "Downloading PDF...", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnRaiseQuery.setOnClickListener {
            AnimUtils.buttonPress(it)
            val intent = Intent(this, RaiseComplaintActivity::class.java).apply {
                putExtra("EXTRA_RELATED_SUBJECT", subject.id)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}
