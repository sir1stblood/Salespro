package com.example.salespro

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

fun Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()

fun Context.roundedBg(color: Int, radiusDp: Int = AppTheme.RADIUS) =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

fun Context.label(
    content: String,
    sizeSp: Float = 14f,
    color: Int = AppTheme.textMain,
    bold: Boolean = false
) = TextView(this).apply {
    text = content
    textSize = sizeSp
    setTextColor(color)
    if (bold) setTypeface(typeface, Typeface.BOLD)
}

fun Context.card(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = roundedBg(AppTheme.surface)
    elevation = dp(2).toFloat()
    setPadding(dp(16), dp(16), dp(16), dp(16))
    layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
        setMargins(dp(16), dp(8), dp(16), dp(8))
    }
}

fun Context.statCard(title: String, value: String, valueColor: Int) =
    card().apply {
        addView(label(title, 13f, AppTheme.textSub))
        addView(label(value, 28f, valueColor, bold = true))
    }

fun Context.placeholderCard(message: String) =
    card().apply { addView(label(message, 14f, AppTheme.textSub)) }

fun Context.screen(title: String, vararg items: View): View {
    val column = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(8), 0, dp(24))
        val heading = label(title, 22f, bold = true)
        heading.setPadding(dp(16), dp(8), dp(16), dp(4))
        addView(heading)
        items.forEach { addView(it) }
    }
    return ScrollView(this).apply { addView(column) }
}