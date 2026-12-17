package com.example.salespro

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

/** One item row: name, Qty x Rate inputs, amount and low-stock warning. */
fun Context.lineRow(
    line: EditLine,
    warn: Boolean,
    onChange: () -> Unit,
    onRemove: () -> Unit
): View {
    val box = card()
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val title = label(line.description, 15f, bold = true)
    title.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
    val close = label("✕", 18f, AppTheme.danger, true)
    close.setPadding(dp(12), dp(4), 0, dp(4))
    close.setOnClickListener { onRemove() }
    head.addView(title)
    head.addView(close)

    val warning = label("", 12f, AppTheme.warning, true)
    val amount = label("", 14f, AppTheme.primary, true)
    fun refresh() {
        val low = warn && line.isProduct && line.qty > line.stock
        warning.text = if (low) {
            "⚠ Low stock: only ${qty(line.stock)} ${line.unit} available"
        } else ""
        warning.visibility = if (low) View.VISIBLE else View.GONE
        amount.text = "Amount: ${money(line.amount)}"
    }

    val qtyIn = input("Qty", numText(line.qty), DECIMAL_INPUT)
    val rateIn = input("Rate", numText(line.rate), DECIMAL_INPUT)
    qtyIn.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
        setMargins(0, dp(6), dp(6), dp(6))
    }
    rateIn.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
        setMargins(dp(6), dp(6), 0, dp(6))
    }
    qtyIn.onTextChanged { line.qty = it.toNum(); refresh(); onChange() }
    rateIn.onTextChanged { line.rate = it.toNum(); refresh(); onChange() }
    val inputs = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        addView(qtyIn)
        addView(rateIn)
    }

    box.addView(head)
    box.addView(warning)
    box.addView(label("Qty   ×   Rate", 11f, AppTheme.textSub))
    box.addView(inputs)
    box.addView(amount)
    refresh()
    return box
}