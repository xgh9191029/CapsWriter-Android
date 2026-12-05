package com.capswriter.offline.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.capswriter.offline.R
import com.capswriter.offline.service.CapsWriterAccessibilityService
import com.capswriter.offline.util.AppPrefs

class AppListActivity : AppCompatActivity() {

    data class AppEntry(val label: String, val packageName: String)

    private lateinit var prefs: AppPrefs
    private lateinit var listView: ListView
    private lateinit var emptyView: TextView
    private lateinit var search: EditText
    private var resident = false
    private var allApps: List<AppEntry> = emptyList()
    private var visibleApps: List<AppEntry> = emptyList()
    private val selected = mutableSetOf<String>()
    private var adapter: AppAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_list)
        prefs = AppPrefs(this)
        resident = intent.getBooleanExtra(EXTRA_RESIDENT, false)
        selected.clear()
        selected.addAll(if (resident) prefs.residentPackages else prefs.blacklistPackages)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvTitle).setText(
            if (resident) R.string.resident_select else R.string.blacklist_select
        )
        listView = findViewById(R.id.listApps)
        emptyView = findViewById(R.id.tvEmpty)
        search = findViewById(R.id.etSearch)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilter(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        Thread {
            val apps = loadApps()
            runOnUiThread {
                allApps = apps
                applyFilter(search.text?.toString().orEmpty())
            }
        }.start()
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved: List<ResolveInfo> = packageManager.queryIntentActivities(intent, 0)
        return resolved.mapNotNull { it.activityInfo?.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != packageName }
            .map {
                AppEntry(
                    packageManager.getApplicationLabel(it).toString(),
                    it.packageName,
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun applyFilter(query: String) {
        val trimmed = query.trim()
        visibleApps = if (trimmed.isBlank()) {
            allApps
        } else {
            allApps.filter {
                it.label.contains(trimmed, ignoreCase = true) ||
                    it.packageName.contains(trimmed, ignoreCase = true)
            }
        }
        emptyView.visibility = if (visibleApps.isEmpty()) View.VISIBLE else View.GONE
        emptyView.setText(R.string.no_apps_found)
        adapter = AppAdapter(this, visibleApps, resident, selected) { app ->
            selected.add(app.packageName)
            prefs.residentPackages = selected.toSet()
            when {
                !prefs.enabled -> toast(getString(R.string.calibration_disabled))
                CapsWriterAccessibilityService.instance == null ->
                    toast(getString(R.string.calibration_service_missing))
                CapsWriterAccessibilityService.instance
                    ?.startResidentCalibration(app.packageName) == true ->
                    toast(getString(R.string.resident_calibrate_started))
                else -> toast(getString(R.string.calibration_service_missing))
            }
        }
        listView.adapter = adapter
    }

    private fun persist() {
        if (resident) prefs.residentPackages = selected.toSet() else prefs.blacklistPackages = selected.toSet()
        CapsWriterAccessibilityService.instance?.refreshOverlay()
    }

    override fun onPause() {
        super.onPause()
        persist()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private class AppAdapter(
        private val context: Context,
        private val apps: List<AppEntry>,
        private val resident: Boolean,
        private val selected: MutableSet<String>,
        private val onCalibrate: (AppEntry) -> Unit,
    ) : BaseAdapter() {

        override fun getCount(): Int = apps.size
        override fun getItem(position: Int): AppEntry = apps[position]
        override fun getItemId(position: Int): Long = apps[position].packageName.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: android.view.LayoutInflater.from(context)
                .inflate(R.layout.item_app_choice, parent, false)
            val app = apps[position]
            val check = view.findViewById<CheckBox>(R.id.cbSelected)
            check.setOnCheckedChangeListener(null)
            check.isChecked = app.packageName in selected
            check.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) selected.add(app.packageName) else selected.remove(app.packageName)
            }
            view.findViewById<TextView>(R.id.tvAppName).text = app.label
            view.findViewById<TextView>(R.id.tvPackage).text = app.packageName
            val calibrate = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCalibrate)
            calibrate.visibility = if (resident) View.VISIBLE else View.GONE
            calibrate.setOnClickListener { onCalibrate(app) }
            return view
        }
    }

    companion object {
        const val EXTRA_RESIDENT = "resident"
    }
}
