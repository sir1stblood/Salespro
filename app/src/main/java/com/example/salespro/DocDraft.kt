package com.example.salespro

/** One editable row of the document form. */
class EditLine(
    val itemId: Long,
    val description: String,
    val unit: String,
    val stock: Double,
    val isProduct: Boolean,
    var qty: Double,
    var rate: Double,
    val purchaseRate: Double = 0.0
) {
    val amount: Double get() = qty * rate

    fun toLine() = DocumentLine(
        itemId = itemId,
        description = description,
        qty = qty,
        rate = rate,
        purchaseRate = purchaseRate
    )
}

/** All editable numbers of a document, shared by the form and totals panel. */
class DocDraft {
    val lines = mutableListOf<EditLine>()
    var discount = 0.0
    var tax = 0.0
    var paid = 0.0

    val subtotal: Double get() = lines.sumOf { it.amount }
    val total: Double get() = subtotal - discount + tax
    val due: Double get() = total - paid

    fun load(doc: Document) {
        discount = doc.discount
        tax = doc.tax
        paid = doc.paid
        lines.clear()
        LineRepo.forDoc(doc.id).forEach { lines.add(it.toEditLine()) }
    }
}

fun DocumentLine.toEditLine(): EditLine {
    val item = if (itemId > 0) ItemRepo.get(itemId) else null
    return EditLine(
        itemId = itemId,
        description = description,
        unit = item?.unit ?: "",
        stock = item?.stock ?: 0.0,
        isProduct = item?.type == ItemType.PRODUCT,
        qty = qty,
        rate = rate,
        purchaseRate = purchaseRate
    )
}

fun Item.toEditLine(rate: Double): EditLine = EditLine(
    itemId = id,
    description = name,
    unit = unit,
    stock = stock,
    isProduct = type == ItemType.PRODUCT,
    qty = 1.0,
    rate = rate
)