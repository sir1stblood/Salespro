package com.example.salespro

import android.content.Context
import android.widget.LinearLayout

class TotalsPanel(ctx: Context, private val draft: DocDraft, showPaid: Boolean) {

    private val subtotal = ctx.label("", 14f)
    private val total = ctx.label("", 18f, AppTheme.primary, true)
    private val due = ctx.label("", 14f, AppTheme.danger, true)
    val view: LinearLayout = ctx.card()

    init {
        val discountIn = ctx.input("0", numText(draft.discount), DECIMAL_INPUT)
        val taxIn = ctx.input("0", numText(draft.tax), DECIMAL_INPUT)
        discountIn.onTextChanged { draft.discount = it.toNum(); refresh() }
        taxIn.onTextChanged { draft.tax = it.toNum(); refresh() }

        view.addView(subtotal)
        view.addView(ctx.captioned("Discount (amount)", discountIn, 0))
        view.addView(ctx.captioned("Tax (amount)", taxIn, 0))
        if (showPaid) {
            val paidIn = ctx.input("0", numText(draft.paid), DECIMAL_INPUT)
            paidIn.onTextChanged { draft.paid = it.toNum(); refresh() }
            view.addView(ctx.captioned("Paid now", paidIn, 0))
        }
        view.addView(total)
        if (showPaid) view.addView(due)
        refresh()
    }

    fun refresh() {
        subtotal.text = "Subtotal: ${money(draft.subtotal)}"
        total.text = "Total: ${money(draft.total)}"
        due.text = "Due: ${money(draft.due)}"
    }
}