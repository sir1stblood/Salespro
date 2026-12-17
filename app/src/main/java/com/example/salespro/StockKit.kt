package com.example.salespro

/** Runs block in one DB transaction (nesting is fine). */
inline fun <T> inTx(block: () -> T): T {
    val db = Db.db
    db.beginTransaction()
    try {
        val r = block()
        db.setTransactionSuccessful()
        return r
    } finally {
        db.endTransaction()
    }
}

/** sign = +1.0 adds stock, -1.0 removes it. Services are ignored by addStock. */
fun moveStock(lines: List<DocumentLine>, sign: Double) {
    lines.forEach {
        if (it.itemId != 0L) ItemRepo.addStock(it.itemId, sign * it.qty)
    }
}

/** Copies purchase rates (purchase.rate) into sale lines, matched by itemId. */
fun matchRates(sale: List<DocumentLine>, purchase: List<DocumentLine>): List<DocumentLine> {
    val pool = purchase.toMutableList()
    return sale.map { s ->
        val p = pool.firstOrNull { it.itemId == s.itemId }
        if (p != null) {
            pool.remove(p)
            s.copy(purchaseRate = p.rate)
        } else s
    }
}

fun sameLines(a: List<DocumentLine>, b: List<DocumentLine>): Boolean =
    a.size == b.size && a.indices.all {
        a[it].itemId == b[it].itemId && a[it].qty == b[it].qty
    }

fun Document.retotal(lines: List<DocumentLine>): Document {
    val s = lines.sumOf { it.amount }
    return copy(subtotal = s, total = s - discount + tax)
}