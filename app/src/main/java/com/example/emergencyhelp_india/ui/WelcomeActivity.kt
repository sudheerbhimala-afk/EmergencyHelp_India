package com.example.emergencyhelp_india.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.emergencyhelp_india.data.repository.AppStatePreferences
import com.example.emergencyhelp_india.databinding.ActivityWelcomeBinding
import com.example.emergencyhelp_india.util.EmergencyBeaconHelper

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding
    private lateinit var appStatePreferences: AppStatePreferences
    private lateinit var beaconHelper: EmergencyBeaconHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Android launcher re-entry fix: If app is already running in background, don't recreate launcher task
        if (!isTaskRoot
            && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
            && intent.action != null
            && intent.action == Intent.ACTION_MAIN) {
            finish()
            return
        }

        appStatePreferences = AppStatePreferences(this)
        val isExplicitPreview = intent.getBooleanExtra(EXTRA_SHOW_WELCOME, false)

        // 2. If onboarding is already completed and this wasn't explicitly launched by user, skip to MainActivity
        if (appStatePreferences.isOnboardingCompleted() && !isExplicitPreview) {
            val mainIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_FORWARD_RESULT
            }
            startActivity(mainIntent)
            finish()
            return
        }

        try {
            binding = ActivityWelcomeBinding.inflate(layoutInflater)
            setContentView(binding.root)

            beaconHelper = EmergencyBeaconHelper(this)

            if (isExplicitPreview) {
                binding.btnGetStarted.text = "Back to Emergency Dashboard"
            }

            binding.btnGetStarted.setOnClickListener {
                beaconHelper.performHapticClick()
                appStatePreferences.setOnboardingCompleted(true)
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        } catch (t: Throwable) {
            android.util.Log.e("WelcomeActivity", "Error setting up WelcomeActivity", t)
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    companion object {
        const val EXTRA_SHOW_WELCOME = "extra_show_welcome"
    }
}
