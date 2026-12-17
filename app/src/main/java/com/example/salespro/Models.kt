package com.example.salespro

object DocType {
    const val QUOTATION = "QUOTATION"
    const val INVOICE = "INVOICE"
    const val PURCHASE = "PURCHASE"
}

object ItemType {
    const val PRODUCT = "PRODUCT"
    const val SERVICE = "SERVICE"
}

object Status {
    const val OPEN = "OPEN"
    const val CONVERTED = "CONVERTED"
    const val UNPAID = "UNPAID"
    const val PARTIAL = "PARTIAL"
    const val PAID = "PAID"
    const val DRAFT = "DRAFT"
    const val COMPLETED = "COMPLETED"
}

object ProfitStatus {
    const val NONE = "NONE"
    const val PENDING = "PENDING"
    const val CALCULATED = "CALCULATED"
}

object JobStatus {
    const val RECEIVED = "RECEIVED"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val COMPLETED = "COMPLETED"
}

data class Party(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = ""
)

data class Item(
    val id: Long = 0,
    val name: String,
    val type: String = ItemType.PRODUCT,
    val unit: String = "pcs",
    val stock: Double = 0.0,
    val saleRate: Double = 0.0,
    val purchaseRate: Double = 0.0
)

data class Document(
    val id: Long = 0,
    val type: String,
    val number: String = "",
    val date: Long = System.currentTimeMillis(),
    val partyId: Long = 0,
    val partyName: String = "",
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double = 0.0,
    val paid: Double = 0.0,
    val status: String = "",
    val linkedDocId: Long = 0,
    val profitStatus: String = ProfitStatus.NONE,
    val validUntil: Long = 0,
    val supplierInvNo: String = "",
    val notes: String = ""
)

data class DocumentLine(
    val id: Long = 0,
    val docId: Long = 0,
    val itemId: Long = 0,
    val description: String,
    val qty: Double,
    val rate: Double,
    val purchaseRate: Double = 0.0
) {
    val amount: Double get() = qty * rate
}

data class Payment(
    val id: Long = 0,
    val customerId: Long,
    val docId: Long = 0,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val note: String = ""
)

data class ServiceJob(
    val id: Long = 0,
    val customerId: Long,
    val title: String,
    val status: String = JobStatus.RECEIVED,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)