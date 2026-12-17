package com.example.salespro

import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

const val DECIMAL_INPUT =
    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

/** A small grey caption above a field. */
fun Context.captioned(caption: String, field: View, side: Int = 16): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(side), dp(4), dp(side), dp(2))
        addView(label(caption, 12f, AppTheme.textSub))
        addView(field)
    }

/** A tappable field that looks like an input (opens a picker). */
fun Context.pickerField(initial: String, onClick: () -> Unit): TextView =
    label(initial, 15f).apply {
        background = roundedBg(AppTheme.surface, 12)
        setPadding(dp(14), dp(14), dp(14), dp(14))
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(0, dp(6), 0, dp(6))
        }
        setOnClickListener { onClick() }
    }

/** Page header with a Back button and a title. */
fun Context.formHeader(title: String, onBack: () -> Unit): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16), dp(8), dp(16), dp(4))
        val back = label("‹ Back", 16f, AppTheme.primary, true)
        back.setPadding(0, dp(8), dp(16), dp(8))
        back.setOnClickListener { onBack() }
        addView(back)
        addView(label(title, 20f, bold = true))
    }