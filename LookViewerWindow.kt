package com.ryb.keyboard.clipboardviewer

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min

class LookViewerWindow(private val context: Context) {
    private var popup: PopupWindow? = null
    private var lastWidthPx: Int = dp(320)
    private var lastHeightPx: Int = dp(220)

    @SuppressLint("ClickableViewAccessibility")
    fun show(text: String, anchorView: View, onCopyAll: (String) -> Unit, onPasteAll: (String) -> Unit) {
        dismiss()
        val maxWidth = max(dp(220), anchorView.width - dp(12))
        val loc = IntArray(2)
        anchorView.getLocationOnScreen(loc)
        val maxHeight = max(dp(120), loc[1] - dp(32))

        val initialW = min(lastWidthPx, maxWidth)
        val initialH = min(lastHeightPx, maxHeight)

        val container = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#22262B"))
                cornerRadius = dp(8).toFloat()
                setStroke(dp(1), Color.parseColor("#3D444C"))
            }
        }

        val vScroll = ScrollView(context)
        val hScroll = HorizontalScrollView(context)
        val body = TextView(context).apply {
            this.text = text
            setTextColor(Color.parseColor("#E9EDF0"))
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(12))
            setTextIsSelectable(true)
            setLineSpacing(dp(4).toFloat(), 1.0f)
        }
        hScroll.addView(body)
        vScroll.addView(hScroll)

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(vScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        container.addView(column, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        val window = PopupWindow(container, initialW, initialH, false).apply {
            isOutsideTouchable = false
            elevation = dp(8).toFloat()
        }

        val handle = View(context).apply {
            layoutParams = FrameLayout.LayoutParams(dp(28), dp(28), Gravity.BOTTOM or Gravity.END)
            var startX = 0f; var startY = 0f; var startW = initialW; var startH = initialH
            setOnTouchListener { _, ev ->
                when (ev.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = ev.rawX; startY = ev.rawY; startW = window.width; startH = window.height; true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val savedY = vScroll.scrollY; val savedX = hScroll.scrollX
                        val nextW = min(max((startW + (ev.rawX - startX)).toInt(), dp(220)), maxWidth)
                        val nextH = min(max((startH - (ev.rawY - startY)).toInt(), dp(120)), maxHeight)
                        lastWidthPx = nextW; lastHeightPx = nextH
                        window.update(nextW, nextH)
                        vScroll.post { vScroll.scrollTo(0, savedY) }
                        hScroll.post { hScroll.scrollTo(savedX, 0) }
                        true
                    }
                    else -> false
                }
            }
        }
        container.addView(handle)
        window.showAtLocation(anchorView, Gravity.BOTTOM or Gravity.START, dp(6), anchorView.height + dp(6))
        popup = window
    }

    fun dismiss() { popup?.dismiss(); popup = null }
    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
}
