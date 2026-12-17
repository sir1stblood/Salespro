package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout

fun Context.docCard(d: Document, onClick: () -> Unit): View = card().apply {
    addView(label("${d.number}  •  ${dateText(d.date)}", 13f, AppTheme.textSub))
    addView(label(d.partyName, 16f, bold = true))

    val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val total = label("Total ${money(d.total)}", 14f, bold = true)
    total.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    row.addView(total)
    row.addView(label(statusText(d.status), 13f, statusColor(d.status), true))
    addView(row)

    setOnClickListener { onClick() }
}