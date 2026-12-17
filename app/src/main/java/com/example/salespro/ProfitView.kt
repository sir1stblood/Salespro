package com.example.salespro

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView

private fun Context.profitRow(l: DocumentLine, profit: Double): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(AppTheme.surface)
        setPadding(dp(16), dp(10), dp(16), dp(10))
        addView(label(l.description, 15f, bold = true))
        addView(label(
            "Qty ${qty(l.qty)}  •  Sale ${money(l.rate)}  •  Purchase ${money(l.purchaseRate)}",
            13f, AppTheme.textSub
        ))
        val color = if (profit >= 0) AppTheme.success else AppTheme.danger
        addView(label("Profit: ${money(profit)}", 15f, color, bold = true))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(dp(16), dp(4), dp(16), dp(4)) }
    }

/** Read-only profit page of an invoice (computed, nothing stored). */
fun Context.profitView(inv: Document, onBack: () -> Unit): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, 0, 0, dp(32))
    }
    col.addView(formHeader("Profit  •  ${inv.number}") { onBack() })
    val purchase = DocumentRepo.get(inv.linkedDocId)
    if (purchase == null || purchase.status != Status.COMPLETED) {
        val ref = purchase?.number ?: "the purchase"
        col.addView(placeholderCard(
            "Profit Pending\nComplete $ref with a supplier and purchase rates."
        ))
    } else {
        val lines = matchRates(LineRepo.forDoc(inv.id), LineRepo.forDoc(purchase.id))
        var gross = 0.0
        lines.forEach { l ->
            val p = (l.rate - l.purchaseRate) * l.qty
            gross += p
            col.addView(profitRow(l, p))
        }
        val net = gross - inv.discount
        val sum = label("Gross profit: ${money(gross)}", 14f, AppTheme.textSub)
        sum.setPadding(dp(16), dp(12), dp(16), 0)
        col.addView(sum)
        val disc = label("Discount: -${money(inv.discount)}", 14f, AppTheme.textSub)
        disc.setPadding(dp(16), 0, dp(16), 0)
        col.addView(disc)
        val color = if (net >= 0) AppTheme.success else AppTheme.danger
        val total = label("Total Profit: ${money(net)}", 22f, color, bold = true)
        total.setPadding(dp(16), dp(8), dp(16), 0)
        col.addView(total)
    }
    return ScrollView(this).apply { addView(col) }
}