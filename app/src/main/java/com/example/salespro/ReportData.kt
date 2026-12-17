package com.example.salespro

import java.util.Calendar

data class ReportSummary(
    val sales: Double,
    val invoiceCount: Int,
    val profit: Double,
    val pendingProfit: Int
)

data class DueRow(val name: String, val due: Double)

object ReportData {
    const val LOW_STOCK_LIMIT = 5.0

    fun monthStart(): Long = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun invoices(from: Long): List<Document> =
        DocumentRepo.byType(DocType.INVOICE).filter { it.date >= from }

    /** null = profit still pending. */
    fun invoiceProfit(inv: Document): Double? {
        val purchase = DocumentRepo.get(inv.linkedDocId) ?: return null
        if (purchase.status != Status.COMPLETED) return null
        val lines = matchRates(
            LineRepo.forDoc(inv.id), LineRepo.forDoc(purchase.id)
        )
        var gross = 0.0
        lines.forEach { gross += (it.rate - it.purchaseRate) * it.qty }
        return gross - inv.discount
    }

    fun summary(from: Long): ReportSummary {
        val list = invoices(from)
        var sales = 0.0
        var profit = 0.0
        var pending = 0
        list.forEach { inv ->
            sales += inv.total
            val p = invoiceProfit(inv)
            if (p == null) pending++ else profit += p
        }
        return ReportSummary(sales, list.size, profit, pending)
    }

    fun receivables(): Double {
        var sum = 0.0
        DocumentRepo.byType(DocType.INVOICE).forEach { sum += it.due() }
        return sum
    }

    fun topDue(limit: Int = 5): List<DueRow> =
        DocumentRepo.byType(DocType.INVOICE)
            .filter { it.due() > 0.0 }
            .groupBy { it.partyId }
            .map { (_, docs) ->
                var d = 0.0
                docs.forEach { d += it.due() }
                DueRow(docs.first().partyName, d)
            }
            .sortedByDescending { it.due }
            .take(limit)

    /** Completed purchases that have a supplier (the payable bills). */
    private fun bills(): List<Document> =
        DocumentRepo.byType(DocType.PURCHASE)
            .filter { it.status == Status.COMPLETED && it.partyId != 0L }

    fun payables(): Double {
        var sum = 0.0
        bills().forEach { sum += it.due() }
        return sum
    }

    fun payableBills(): Int = bills().count { it.due() > 0.004 }

    fun topPayable(limit: Int = 5): List<DueRow> =
        bills()
            .filter { it.due() > 0.004 }
            .groupBy { it.partyId }
            .map { (_, docs) ->
                var d = 0.0
                docs.forEach { d += it.due() }
                DueRow(docs.first().partyName, d)
            }
            .sortedByDescending { it.due }
            .take(limit)

    fun lowStock(): List<Item> =
        ItemRepo.all()
            .filter { it.type == ItemType.PRODUCT && it.stock <= LOW_STOCK_LIMIT }
            .sortedBy { it.stock }
}