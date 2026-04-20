package com.grievease.app.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.grievease.app.R
import com.grievease.app.databinding.ActivityComplaintSuccessBinding
import com.grievease.app.utils.AnimUtils

class ComplaintSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val complaintId = intent.getStringExtra("complaint_id") ?: "#GR-2024-00148"
        binding.tvComplaintId.text = complaintId

        // Animations
        Handler(Looper.getMainLooper()).postDelayed({
            AnimUtils.scaleIn(binding.lottieSuccess, delay = 0)
            AnimUtils.slideUp(binding.tvTitle, delay = 200)
            AnimUtils.slideUp(binding.tvSubtitle, delay = 300)
            AnimUtils.slideUp(binding.tvComplaintId, delay = 400)
            AnimUtils.slideUp(binding.btnTrack, delay = 500)
            AnimUtils.slideUp(binding.btnDashboard, delay = 600)
        }, 200)

        binding.btnTrack.setOnClickListener {
            AnimUtils.buttonPress(it)
            val intent = Intent(this, ComplaintDetailActivity::class.java)
            intent.putExtra("complaint_id", complaintId)
            startActivity(intent)
            finish()
        }

        binding.btnDashboard.setOnClickListener {
            AnimUtils.buttonPress(it)
            finish()
        }
    }
}
