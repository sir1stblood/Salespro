package com.example.salespro

/** The invoice that owns this (auto) purchase draft, if any. */
fun linkedInvoice(purchaseId: Long): Document? =
    DocumentRepo.linkedTo(purchaseId)?.takeIf { it.type == DocType.INVOICE }

/** Saves a purchase. Completed purchases keep stock in step with their lines. */
fun savePurchase(doc: Document, lines: List<DocumentLine>): Long = inTx {
    val wasDone = doc.id != 0L &&
        DocumentRepo.get(doc.id)?.status == Status.COMPLETED
    if (wasDone) moveStock(LineRepo.forDoc(doc.id), -1.0)
    val id = DocumentRepo.save(doc, lines)
    if (doc.status == Status.COMPLETED) moveStock(lines, 1.0)
    syncInvoice(id)
    id
}

/** Mark Completed (done = true) or back to Draft (done = false). */
fun setPurchaseStatus(id: Long, done: Boolean) {
    inTx {
        val p = DocumentRepo.get(id)
        if (p != null && (p.status == Status.COMPLETED) != done) {
            val lines = LineRepo.forDoc(id)
            moveStock(lines, if (done) 1.0 else -1.0)
            val status = if (done) Status.COMPLETED else Status.DRAFT
            DocumentRepo.save(p.copy(status = status), lines)
            syncInvoice(id)
        }
    }
}

/** Copies purchase rates into the linked invoice and updates its profit status. */
fun syncInvoice(purchaseId: Long) {
    val inv = linkedInvoice(purchaseId) ?: return
    val p = DocumentRepo.get(purchaseId) ?: return
    val sale = LineRepo.forDoc(inv.id)
    if (p.status == Status.COMPLETED) {
        val rated = matchRates(sale, LineRepo.forDoc(purchaseId))
        DocumentRepo.save(inv.copy(profitStatus = ProfitStatus.CALCULATED), rated)
    } else {
        val plain = sale.map { it.copy(purchaseRate = 0.0) }
        DocumentRepo.save(inv.copy(profitStatus = ProfitStatus.PENDING), plain)
    }
}