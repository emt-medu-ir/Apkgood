package com.example.godeyes

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val PERMS = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG
    )

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun prefs() = getSharedPreferences("state", MODE_PRIVATE)

    private fun hasPerms(): Boolean = PERMS.all {
        checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplash(false)
        Handler(Looper.getMainLooper()).postDelayed({
            if (!hasPerms()) requestPermissions(PERMS, 1) else afterPerms()
        }, 800)
    }

    override fun onResume() {
        super.onResume()
        if (hasPerms()) afterPerms()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (hasPerms()) {
            afterPerms()
        } else {
            val permanent = PERMS.any { !shouldShowRequestPermissionRationale(it) }
            showSplash(true, permanent)
        }
    }

    private fun afterPerms() {
        val p = prefs()
        if (!p.getBoolean("asked_notif", false)) {
            p.edit().putBoolean("asked_notif", true).apply()
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            return
        }
        if (!p.getBoolean("asked_batt", false)) {
            p.edit().putBoolean("asked_batt", true).apply()
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                try {
                    startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:$packageName")
                        )
                    )
                    return
                } catch (_: Exception) {}
            }
        }
        showSplash(false)
    }

    private fun showSplash(denied: Boolean, permanent: Boolean = false) {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setPadding(dp(32), dp(32), dp(32), dp(32))
        val title = TextView(this)
        title.text = "چشمای خدا"
        title.textSize = 26f
        title.gravity = Gravity.CENTER
        root.addView(title)
        if (denied) {
            val btn = Button(this)
            btn.text = "برای دسترسی کلیک کنید"
            btn.setOnClickListener {
                if (permanent) {
                    startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:$packageName")
                        )
                    )
                } else {
                    requestPermissions(PERMS, 1)
                }
            }
            root.addView(btn)
        }
        setContentView(root)
    }
}
