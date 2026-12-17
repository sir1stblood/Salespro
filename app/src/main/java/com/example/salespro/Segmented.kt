package com.example.salespro

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout

/** A small "pick one" toggle row, e.g. Product | Service. */
class Segmented(
    private val ctx: Context,
    private val options: List<String>,
    initial: Int = 0,
    private val inactiveBg: Int = AppTheme.background,
    private val onChange: (Int) -> Unit = {}
) {
    var selected: Int = initial
        private set

    val view = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(0, ctx.dp(6), 0, ctx.dp(6))
        }
    }

    init {
        draw()
    }

    private fun draw() {
        view.removeAllViews()
        options.forEachIndexed { i, name ->
            val active = i == selected
            val color = if (active) Color.WHITE else AppTheme.textSub
            val tab = ctx.label(name, 14f, color, active)
            tab.gravity = Gravity.CENTER
            tab.setPadding(0, ctx.dp(10), 0, ctx.dp(10))
            tab.background = ctx.roundedBg(
                if (active) AppTheme.primary else inactiveBg, 12
            )
            tab.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                setMargins(ctx.dp(3), 0, ctx.dp(3), 0)
            }
            tab.setOnClickListener {
                selected = i
                draw()
                onChange(i)
            }
            view.addView(tab)
        }
    }
}