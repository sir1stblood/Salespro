package com.example.salespro

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

object AppTheme {
    const val RADIUS = 16
    var dark = false

    fun init(context: Context) {
        val mode = context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK
        dark = mode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun pick(light: String, night: String): Int =
        Color.parseColor(if (dark) night else light)

    val primary: Int get() = pick("#0D2B6B", "#5B8DEF")
    val background: Int get() = pick("#F2F4F8", "#121212")
    val surface: Int get() = pick("#FFFFFF", "#1E1E1E")
    val textMain: Int get() = pick("#1B1F2A", "#F1F1F1")
    val textSub: Int get() = pick("#6B7280", "#A8ADB7")
    val divider: Int get() = pick("#E3E6EC", "#2C2C2C")

    val success: Int = Color.parseColor("#2E9E5B")
    val danger: Int = Color.parseColor("#D64545")
    val warning: Int = Color.parseColor("#E8A317")
}