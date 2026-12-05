package com.capswriter.offline.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.capswriter.offline.R
import com.capswriter.offline.databinding.ActivityHomeBinding
import com.capswriter.offline.service.CapsWriterAccessibilityService
import com.capswriter.offline.service.VoiceForegroundService
import com.capswriter.offline.util.AppPrefs

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var prefs: AppPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = AppPrefs(this)

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.homeToggle.setOnClickListener { toggleVoiceInput() }
        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val enabled = prefs.enabled
        binding.homeToggle.setCardBackgroundColor(
            ContextCompat.getColor(this, if (enabled) R.color.success else R.color.danger)
        )
        binding.tvHomeState.setText(if (enabled) R.string.home_toggle_on else R.string.home_toggle_off)
    }

    private fun toggleVoiceInput() {
        if (prefs.enabled) {
            prefs.enabled = false
            VoiceForegroundService.stop(this)
            render()
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC)
            return
        }
        if (!CapsWriterAccessibilityService.isEnabledInSettings(this)) {
            toast(getString(R.string.toast_need_accessibility))
            openSettings()
            return
        }
        if (prefs.serverUrl.isBlank()) {
            toast(getString(R.string.toast_need_server))
            openSettings()
            return
        }
        try {
            prefs.enabled = true
            VoiceForegroundService.start(this)
            render()
        } catch (error: Exception) {
            prefs.enabled = false
            toast(getString(R.string.toast_foreground_start_failed, error.message ?: error.javaClass.simpleName))
            render()
        }
    }

    private fun openSettings() {
        startActivity(Intent(this, MainActivity::class.java))
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val REQ_MIC = 300
    }
}
