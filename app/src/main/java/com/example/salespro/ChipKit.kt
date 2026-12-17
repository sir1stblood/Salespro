package com.example.salespro

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/** Puts children in rows and wraps to the next row when full. */
class FlowLayout(ctx: Context) : ViewGroup(ctx) {

    private val gap = ctx.dp(8)

    private fun arrange(maxW: Int, doLayout: Boolean): Int {
        var x = 0
        var y = 0
        var rowH = 0
        for (i in 0 until childCount) {
            val c = getChildAt(i)
            if (c.visibility == GONE) continue
            val w = c.measuredWidth
            val h = c.measuredHeight
            if (x > 0 && x + w > maxW) {
                x = 0
                y += rowH + gap
                rowH = 0
            }
            if (doLayout) c.layout(x, y, x + w, y + h)
            x += w + gap
            rowH = maxOf(rowH, h)
        }
        return y + rowH
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val maxW = MeasureSpec.getSize(widthSpec)
        val w = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST)
        val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        for (i in 0 until childCount) measureChild(getChildAt(i), w, h)
        setMeasuredDimension(maxW, arrange(maxW, false))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        arrange(r - l, true)
    }
}

fun Context.chip(
    text: String,
    selected: Boolean,
    onLong: (() -> Unit)? = null,
    onClick: () -> Unit
): TextView {
    val bg = if (selected) AppTheme.primary else AppTheme.background
    val fg = if (selected) Color.WHITE else AppTheme.textMain
    val view = label(text, 14f, fg, selected)
    view.setPadding(dp(14), dp(8), dp(14), dp(8))
    view.background = roundedBg(bg, 20)
    view.setOnClickListener { onClick() }
    val long = onLong
    if (long != null) view.setOnLongClickListener { long(); true }
    return view
}

/** Chips in a wrapping row, optionally ending with a green "+ New" chip. */
fun Context.chipRow(
    texts: List<String>,
    selected: Int,
    onLong: ((Int) -> Unit)? = null,
    onNew: (() -> Unit)? = null,
    newText: String = "+ New",
    onTap: (Int) -> Unit
): View {
    val flow = FlowLayout(this)
    texts.forEachIndexed { i, t ->
        val long = onLong
        val hold: (() -> Unit)? = if (long == null) null else ({ long(i) })
        flow.addView(chip(t, i == selected, hold) { onTap(i) })
    }
    val add = onNew
    if (add != null) {
        val c = chip(newText, false) { add() }
        c.setTextColor(AppTheme.success)
        flow.addView(c)
    }
    return flow
}