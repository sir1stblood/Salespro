package com.example.salespro

fun payStatus(total: Double, paid: Double): String = when {
    paid <= 0.004 -> Status.UNPAID
    paid >= total - 0.004 -> Status.PAID
    else -> Status.PARTIAL
}

fun Document.due(): Double = (total - paid).coerceAtLeast(0.0)

private fun invoicesOf(customerId: Long): List<Document> =
    DocumentRepo.byParty(DocType.INVOICE, customerId)

fun openInvoices(customerId: Long): List<Document> =
    invoicesOf(customerId)
        .filter { it.due() > 0.004 }
        .sortedBy { it.date }

fun customerBalance(customerId: Long): Double =
    invoicesOf(customerId).sumOf { it.total - it.paid }

private fun applyPayment(inv: Document, amount: Double, note: String) {
    val newPaid = inv.paid + amount
    DocumentRepo.save(
        inv.copy(paid = newPaid, status = payStatus(inv.total, newPaid)),
        LineRepo.forDoc(inv.id)
    )
    PaymentRepo.insert(
        Payment(customerId = inv.partyId, docId = inv.id, amount = amount, note = note)
    )
}

/** Returns an error message, or null when saved. */
fun receiveForInvoice(invId: Long, amount: Double, note: String): String? {
    val inv = DocumentRepo.get(invId) ?: return "Invoice not found"
    if (amount <= 0.0) return "Enter an amount"
    if (amount > inv.due() + 0.004) return "Amount is more than the due"
    inTx { applyPayment(inv, amount, note) }
    return null
}

/** Pays the oldest unpaid invoices first. */
fun receiveForCustomer(customerId: Long, amount: Double, note: String): String? {
    if (amount <= 0.0) return "Enter an amount"
    val list = openInvoices(customerId)
    if (amount > list.sumOf { it.due() } + 0.004) return "Amount is more than the balance"
    inTx {
        var left = amount
        for (inv in list) {
            if (left <= 0.004) break
            val part = minOf(left, inv.due())
            applyPayment(inv, part, note)
            left -= part
        }
    }
    return null
}

fun deletePayment(p: Payment) {
    inTx {
        val inv = DocumentRepo.get(p.docId)
        if (inv != null) {
            val np = (inv.paid - p.amount).coerceAtLeast(0.0)
            DocumentRepo.save(
                inv.copy(paid = np, status = payStatus(inv.total, np)),
                LineRepo.forDoc(inv.id)
            )
        }
        PaymentRepo.delete(p.id)
    }
}

/** Call when an invoice is deleted. */
fun deletePaymentsFor(docId: Long) {
    PaymentRepo.forDoc(docId).forEach { PaymentRepo.delete(it.id) }
}