package com.example.salespro

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class BottomNav(
    private val context: Context,
    private val onSelect: (Int) -> Unit
) {
    private val tabs = listOf(
        "🏠" to "Home",
        "👥" to "Customers",
        "📦" to "Items",
        "🧾" to "Documents",
        "📊" to "Reports"
    )
    private val icons = mutableListOf<TextView>()
    private val labels = mutableListOf<TextView>()

    val view: LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        setBackgroundColor(AppTheme.surface)
        elevation = context.dp(8).toFloat()
        setPadding(0, context.dp(8), 0, context.dp(8))
    }

    init {
        tabs.forEachIndexed { index, tab ->
            view.addView(buildItem(index, tab))
        }
    }

    private fun buildItem(index: Int, tab: Pair<String, String>): LinearLayout {
        val icon = context.label(tab.first, 22f)
        val name = context.label(tab.second, 11f, AppTheme.textSub)
        icon.gravity = Gravity.CENTER
        name.gravity = Gravity.CENTER
        icons.add(icon)
        labels.add(name)
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
            addView(icon)
            addView(name)
            setOnClickListener { onSelect(index) }
        }
    }

    fun select(index: Int) {
        labels.forEachIndexed { i, tv ->
            val active = i == index
            tv.setTextColor(if (active) AppTheme.primary else AppTheme.textSub)
            tv.setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
            icons[i].alpha = if (active) 1f else 0.5f
        }
    }
}