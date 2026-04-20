package com.grievease.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.grievease.app.R
import com.grievease.app.databinding.ActivityFacultyMainBinding
import com.grievease.app.fragments.*

class FacultyMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFacultyMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFacultyMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(FacultyDashboardFragment())
        }

        setupBottomNav()
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_faculty_home -> {
                    loadFragment(FacultyDashboardFragment())
                    true
                }
                R.id.nav_faculty_assigned -> {
                    loadFragment(FacultyComplaintsFragment())
                    true
                }
                R.id.nav_faculty_raise -> {
                    startActivity(Intent(this, FacultyRaiseComplaintActivity::class.java))
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    true
                }
                R.id.nav_faculty_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
