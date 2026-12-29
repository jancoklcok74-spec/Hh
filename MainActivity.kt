package com.ryb.keyboard.settings

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Onboarding and status activity.
 * Displays live IME state ("Not enabled", "Enabled but not selected", or "Active keyboard")
 * and provides explicit user buttons:
 *  - ENABLE rYb KEYBOARD
 *  - SELECT rYb KEYBOARD
 */
class MainActivity : AppCompatActivity() {
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(48, 84, 48, 48)
            setBackgroundColor(Color.parseColor("#17191C"))
        }

        val title = TextView(this).apply {
            text = "rYb — Raw Your Behavior"
            textSize = 22f
            setTextColor(Color.parseColor("#E9EDF0"))
        }

        val subtitle = TextView(this).apply {
            text = "Type Your Way. Control Your Flow."
            textSize = 14f
            setTextColor(Color.parseColor("#9BA4AC"))
            setPadding(0, 8, 0, 32)
        }

        statusView = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#83B7D2"))
            setPadding(0, 0, 0, 32)
        }

        val enableBtn = Button(this).apply {
            text = "ENABLE rYb KEYBOARD"
            setBackgroundColor(Color.parseColor("#83B7D2"))
            setTextColor(Color.parseColor("#17191C"))
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        val selectBtn = Button(this).apply {
            text = "SELECT rYb KEYBOARD"
            setBackgroundColor(Color.parseColor("#30363D"))
            setTextColor(Color.parseColor("#E9EDF0"))
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(statusView)
        root.addView(enableBtn)
        root.addView(selectBtn)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()
    }

    private fun updateKeyboardStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imeId = "$packageName/.keyboard.RybInputMethodService"
        val isEnabled = imm.enabledInputMethodList.any { it.id == imeId }
        val defaultIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        val isSelected = defaultIme == imeId

        statusView.text = when {
            isEnabled && isSelected -> "Status: Active keyboard"
            isEnabled -> "Status: Enabled but not selected"
            else -> "Status: Not enabled"
        }
    }
}
