package com.example.salespro

/** Quotation -> Invoice through the normal save path. Returns invoice id (0 = failed). */
fun convertToInvoice(quotationId: Long): Long = inTx {
    val q = DocumentRepo.get(quotationId)
    if (q == null) 0L else {
        val lines = LineRepo.forDoc(q.id)
            .map { it.copy(id = 0, docId = 0, purchaseRate = 0.0) }
        val inv = Document(
            type = DocType.INVOICE,
            number = DocumentRepo.nextNumber(DocType.INVOICE),
            partyId = q.partyId, partyName = q.partyName,
            subtotal = q.subtotal, discount = q.discount,
            tax = q.tax, total = q.total, paid = 0.0,
            status = Status.UNPAID, notes = q.notes
        )
        val id = saveDocument(inv, lines)
        DocumentRepo.save(
            q.copy(status = Status.CONVERTED, linkedDocId = id),
            LineRepo.forDoc(q.id)
        )
        id
    }
}