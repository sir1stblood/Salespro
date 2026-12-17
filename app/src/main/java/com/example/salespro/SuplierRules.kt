package com.example.salespro

/** Only COMPLETED purchases (with a supplier) count as payable bills. */
private fun billsOf(supplierId: Long): List<Document> =
    DocumentRepo.byParty(DocType.PURCHASE, supplierId)
        .filter { it.status == Status.COMPLETED }

fun openPurchases(supplierId: Long): List<Document> =
    billsOf(supplierId).filter { it.due() > 0.004 }.sortedBy { it.date }

fun supplierBalance(supplierId: Long): Double =
    billsOf(supplierId).sumOf { it.total - it.paid }

private fun applySupplierPayment(bill: Document, amount: Double, note: String) {
    DocumentRepo.save(
        bill.copy(paid = bill.paid + amount),
        LineRepo.forDoc(bill.id)
    )
    SupplierPayRepo.insert(
        Payment(customerId = bill.partyId, docId = bill.id, amount = amount, note = note)
    )
}

/** Returns an error message, or null when saved. */
fun payForPurchase(billId: Long, amount: Double, note: String): String? {
    val bill = DocumentRepo.get(billId) ?: return "Purchase not found"
    if (amount <= 0.0) return "Enter an amount"
    if (amount > bill.due() + 0.004) return "Amount is more than the due"
    inTx { applySupplierPayment(bill, amount, note) }
    return null
}

/** Pays the oldest unpaid purchases first. */
fun payForSupplier(supplierId: Long, amount: Double, note: String): String? {
    if (amount <= 0.0) return "Enter an amount"
    val list = openPurchases(supplierId)
    if (amount > list.sumOf { it.due() } + 0.004) return "Amount is more than the balance"
    inTx {
        var left = amount
        for (bill in list) {
            if (left <= 0.004) break
            val part = minOf(left, bill.due())
            applySupplierPayment(bill, part, note)
            left -= part
        }
    }
    return null
}

fun deleteSupplierPayment(p: Payment) {
    inTx {
        val bill = DocumentRepo.get(p.docId)
        if (bill != null) {
            DocumentRepo.save(
                bill.copy(paid = (bill.paid - p.amount).coerceAtLeast(0.0)),
                LineRepo.forDoc(bill.id)
            )
        }
        SupplierPayRepo.delete(p.id)
    }
}

/** Call when a purchase is deleted. */
fun deleteSupplierPaymentsFor(docId: Long) {
    SupplierPayRepo.forDoc(docId).forEach { SupplierPayRepo.delete(it.id) }
}