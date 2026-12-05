package com.capswriter.offline.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.capswriter.offline.R
import com.capswriter.offline.util.AppPrefs

class RecentActivity : AppCompatActivity() {
    private lateinit var prefs: AppPrefs
    private lateinit var text: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recent)
        prefs = AppPrefs(this)
        text = findViewById(R.id.tvRecent)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnClear).setOnClickListener {
            prefs.recentResults = emptyList()
            render()
        }
        render()
    }

    private fun render() {
        text.text = if (prefs.recentResults.isEmpty()) {
            getString(R.string.recent_empty)
        } else {
            prefs.recentResults.mapIndexed { index, value -> "${index + 1}. $value" }.joinToString("\n")
        }
    }
}
