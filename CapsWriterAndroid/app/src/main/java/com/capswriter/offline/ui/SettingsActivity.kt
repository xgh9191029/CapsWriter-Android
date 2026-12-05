package com.capswriter.offline.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.capswriter.offline.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnCommon.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        binding.btnResidentApps.setOnClickListener {
            startActivity(
                Intent(this, AppListActivity::class.java)
                    .putExtra(AppListActivity.EXTRA_RESIDENT, true)
            )
        }
        binding.btnBlacklist.setOnClickListener {
            startActivity(
                Intent(this, AppListActivity::class.java)
                    .putExtra(AppListActivity.EXTRA_RESIDENT, false)
            )
        }
        binding.btnRecent.setOnClickListener {
            startActivity(Intent(this, RecentActivity::class.java))
        }
        binding.btnLogs.setOnClickListener {
            startActivity(Intent(this, LogsActivity::class.java))
        }
        binding.btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }
}
