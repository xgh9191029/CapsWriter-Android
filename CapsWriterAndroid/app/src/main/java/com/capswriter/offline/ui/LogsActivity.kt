package com.capswriter.offline.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.capswriter.offline.R
import com.capswriter.offline.util.AppLog

class LogsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logs)
        val text = findViewById<TextView>(R.id.tvLogs)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnClear).setOnClickListener {
            AppLog.clear()
            render(text)
        }
        render(text)
    }

    private fun render(text: TextView) {
        val lines = AppLog.snapshot()
        text.text = if (lines.isEmpty()) getString(R.string.logs_empty) else lines.joinToString("\n")
    }
}
