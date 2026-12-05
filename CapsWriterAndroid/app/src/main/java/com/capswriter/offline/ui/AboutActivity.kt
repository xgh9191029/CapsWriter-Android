package com.capswriter.offline.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.capswriter.offline.BuildConfig
import com.capswriter.offline.R
import com.capswriter.offline.net.UpdateChecker
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnUpstream).setOnClickListener {
            open("https://github.com/HaujetZhao/CapsWriter-Offline")
        }
        findViewById<android.view.View>(R.id.btnRepo).setOnClickListener {
            open("https://github.com/xgh9191029/CapsWriter-Android")
        }
        findViewById<android.view.View>(R.id.btnCheckUpdate).setOnClickListener {
            checkUpdate()
        }
    }

    private fun checkUpdate() {
        UpdateChecker.check { update ->
            if (isFinishing || isDestroyed) return@check
            if (update == null || !UpdateChecker.isNewer(update.version, BuildConfig.VERSION_NAME)) {
                toast(getString(R.string.update_none))
                return@check
            }
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.update_available_title)
                .setMessage(getString(R.string.update_available_message, BuildConfig.VERSION_NAME, update.version))
                .setPositiveButton(R.string.update_button_github) { _, _ -> open(update.pageUrl) }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun open(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { toast(getString(R.string.update_browser_failed)) }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
