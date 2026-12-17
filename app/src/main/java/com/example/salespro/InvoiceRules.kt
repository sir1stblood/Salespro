package com.example.salespro

private fun blankDraft(inv: Document) = Document(
    type = DocType.PURCHASE,
    number = DocumentRepo.nextNumber(DocType.PURCHASE),
    date = inv.date,
    status = Status.DRAFT,
    notes = "Auto-created for ${inv.number}"
)

/** Purchase lines for an invoice; keeps rates already entered (matched by item). */
private fun draftLines(lines: List<DocumentLine>, old: List<DocumentLine>): List<DocumentLine> {
    val pool = old.toMutableList()
    return lines.map { l ->
        val p = pool.firstOrNull { it.itemId == l.itemId }
        if (p != null) pool.remove(p)
        DocumentLine(
            itemId = l.itemId, description = l.description,
            qty = l.qty, rate = p?.rate ?: 0.0
        )
    }
}

/** Error text when an edited invoice total is lower than the amount already paid. */
fun invoiceEditBlock(doc: Document): String? {
    if (doc.id == 0L) return null
    val paid = DocumentRepo.get(doc.id)?.paid ?: return null
    if (doc.total < paid - 0.004) {
        return "Total cannot be less than the paid amount (" + money(paid) + ")"
    }
    return null
}

/**
 * Invoice rules: reduce stock, auto Purchase Draft, profit status,
 * and paid status (recalculated from the stored paid amount).
 * Invoices from step 5 have linkedDocId = 0: their stock was never reduced,
 * so nothing is given back for them.
 */
fun saveInvoice(doc: Document, lines: List<DocumentLine>): Long = inTx {
    val old = if (doc.id != 0L) LineRepo.forDoc(doc.id) else emptyList()
    if (doc.linkedDocId != 0L) moveStock(old, 1.0)
    moveStock(lines, -1.0)
    val draft = DocumentRepo.get(doc.linkedDocId)
    var saleLines = lines.map { it.copy(purchaseRate = 0.0) }
    var profit = ProfitStatus.PENDING
    val draftId: Long
    if (draft == null) {
        draftId = DocumentRepo.save(blankDraft(doc), draftLines(lines, emptyList()))
    } else {
        draftId = draft.id
        val rows = LineRepo.forDoc(draft.id)
        if (sameLines(old, lines)) {
            if (draft.status == Status.COMPLETED) {
                saleLines = matchRates(lines, rows)
                profit = ProfitStatus.CALCULATED
            }
        } else {
            if (draft.status == Status.COMPLETED) moveStock(rows, -1.0)
            val fresh = draftLines(lines, rows)
            DocumentRepo.save(draft.copy(status = Status.DRAFT).retotal(fresh), fresh)
        }
    }
    val paid = if (doc.id != 0L) DocumentRepo.get(doc.id)?.paid ?: 0.0 else 0.0
    DocumentRepo.save(
        doc.copy(
            linkedDocId = draftId,
            profitStatus = profit,
            paid = paid,
            status = payStatus(doc.total, paid)
        ),
        saleLines
    )
}