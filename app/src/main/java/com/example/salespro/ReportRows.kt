package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout

fun Context.reportSection(text: String): View =
    label(text, 16f, bold = true).apply {
        setPadding(dp(16), dp(16), dp(16), dp(4))
    }

fun Context.reportRow(
    left: String,
    right: String,
    rightColor: Int = AppTheme.textMain
): View = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    background = roundedBg(AppTheme.surface)
    setPadding(dp(16), dp(12), dp(16), dp(12))
    layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
        setMargins(dp(16), dp(4), dp(16), dp(4))
    }
    addView(label(left, 15f).apply {
        layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    })
    addView(label(right, 15f, rightColor, bold = true))
}

private fun Context.periodTab(text: String, on: Boolean, click: () -> Unit) =
    label(text, 14f, if (on) 0xFFFFFFFF.toInt() else AppTheme.textSub, bold = true)
        .apply {
            gravity = android.view.Gravity.CENTER
            background = roundedBg(if (on) 0xFF1565C0.toInt() else AppTheme.surface)
            setPadding(0, dp(10), 0, dp(10))
            layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            setOnClickListener { click() }
        }

fun Context.periodToggle(monthly: Boolean, onPick: (Boolean) -> Unit): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(12), dp(8), dp(12), dp(8))
        addView(periodTab("This Month", monthly) { onPick(true) })
        addView(periodTab("All Time", !monthly) { onPick(false) })
    }