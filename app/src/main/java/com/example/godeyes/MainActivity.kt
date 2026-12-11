package com.example.godeyes

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplash()
    }

    private fun showSplash() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setPadding(dp(32), dp(32), dp(32), dp(32))
        val title = TextView(this)
        title.text = "چشمای خدا"
        title.textSize = 26f
        title.gravity = Gravity.CENTER
        val bar = ProgressBar(this)
        bar.setPadding(0, dp(24), 0, 0)
        root.addView(title)
        root.addView(bar)
        setContentView(root)
        Handler(Looper.getMainLooper()).postDelayed({ askPermissions() }, 1400)
    }

    private fun askPermissions() {
        requestPermissions(
            arrayOf(
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG
            ), 1
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        showDone()
    }

    private fun showDone() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(24), dp(80), dp(24), dp(24))

        val t = TextView(this)
        t.text = "آماده است."
        t.textSize = 20f
        root.addView(t)

        val note = TextView(this)
        note.text = "برای دریافت اعلان‌های سایر برنامه‌ها، این دکمه را بزن و برنامه را فعال کن:"
        note.setPadding(0, dp(24), 0, dp(8))
        root.addView(note)

        val notifBtn = Button(this)
        notifBtn.text = "فعال‌سازی دسترسی اعلان‌ها"
        notifBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        root.addView(notifBtn)

        val battBtn = Button(this)
        battBtn.text = "غیرفعال کردن محدودیت باتری"
        battBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS))
        }
        root.addView(battBtn)

        setContentView(root)
    }
}
