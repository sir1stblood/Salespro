package com.example.salespro

import android.widget.LinearLayout

internal fun DocumentForm.addExtraButtons(col: LinearLayout) {
    val e = existing
    if (!isPurchase && e != null) {
        col.addView(ctx.button("Print / Save PDF") { ctx.printDoc(e) })
        col.addView(ctx.button("Share") { ctx.shareDoc(e) })
    }
    if (isSale && e != null) {
        col.addView(ctx.button("Profit", AppTheme.success) { showProfit(e) })
    }
    if (type == DocType.QUOTATION && e != null && e.status == Status.OPEN) {
        col.addView(ctx.button("Convert to Invoice", AppTheme.success) { convert(e) })
    }
    if (isPurchase && e != null && e.status == Status.COMPLETED) {
        col.addView(ctx.button("Mark as Draft", AppTheme.danger) { uncomplete(e) })
    } else if (isPurchase) {
        col.addView(ctx.button("Mark Completed", AppTheme.success) { complete() })
    }
}

/** Opens the add-line screen over the form. Back returns to the form. */
internal fun DocumentForm.openAddLine() {
    val previous = Back.handler
    val back = {
        holder.removeAllViews()
        holder.addView(form)
        Back.handler = previous
    }
    Back.handler = { back(); true }
    holder.removeAllViews()
    holder.addView(ctx.addLineView(isSale, isPurchase, { back() }) { item ->
        val rate = if (isPurchase) item.purchaseRate else item.saleRate
        draft.lines.add(item.toEditLine(rate))
        renderLines()
        totals.refresh()
        back()
    })
}

internal fun DocumentForm.complete() {
    if (draft.lines.any { it.rate <= 0.0 }) {
        ctx.toast("Enter a purchase rate for every item.")
        return
    }
    val id = saveNow(true)
    if (id == 0L) return
    setPurchaseStatus(id, true)
    ctx.toast("Purchase completed. Stock updated.")
    onClose()
}

internal fun DocumentForm.uncomplete(e: Document) {
    ctx.confirm("Mark as Draft", "Stock added by ${e.number} will be removed.") {
        setPurchaseStatus(e.id, false)
        onClose()
    }
}

internal fun DocumentForm.convert(e: Document) {
    ctx.confirm("Convert", "Create an invoice from ${e.number}?") {
        val id = saveNow(true)
        val invId = if (id == 0L) 0L else convertToInvoice(id)
        if (invId != 0L) {
            ctx.toast("Invoice ${DocumentRepo.get(invId)?.number} created")
            onClose()
        }
    }
}

internal fun DocumentForm.showProfit(e: Document) {
    val previous = Back.handler
    val back = {
        holder.removeAllViews()
        holder.addView(form)
        Back.handler = previous
    }
    Back.handler = { back(); true }
    holder.removeAllViews()
    holder.addView(ctx.profitView(DocumentRepo.get(e.id) ?: e) { back() })
}