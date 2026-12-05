package com.capswriter.offline

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.capswriter.offline.util.AppPrefs

class CapsWriterApp : Application() {
    override fun onCreate() {
        super.onCreate()
        applyTheme(AppPrefs(this).themeMode)
    }

    private fun applyTheme(mode: String) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}
