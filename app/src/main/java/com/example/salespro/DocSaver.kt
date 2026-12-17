package com.example.salespro

import android.content.Context

/**
 * The ONE place where documents are saved or deleted.
 * Business rules live in InvoiceRules.kt and PurchaseRules.kt.
 */
fun saveDocument(doc: Document, lines: List<DocumentLine>): Long = when (doc.type) {
    DocType.INVOICE -> saveInvoice(doc, lines)
    DocType.PURCHASE -> savePurchase(doc, lines)
    else -> DocumentRepo.save(doc, lines)
}

/** A purchase that belongs to an invoice cannot be deleted alone. */
fun deleteBlockReason(doc: Document): String? {
    if (doc.type != DocType.PURCHASE) return null
    val inv = linkedInvoice(doc.id) ?: return null
    return "This purchase belongs to ${inv.number}. Delete the invoice instead."
}

private fun deleteInvoice(inv: Document) {
    deletePaymentsFor(inv.id)
    if (inv.linkedDocId != 0L) moveStock(LineRepo.forDoc(inv.id), 1.0)
    val draft = DocumentRepo.get(inv.linkedDocId)
    if (draft != null) {
        if (draft.status == Status.COMPLETED) {
            moveStock(LineRepo.forDoc(draft.id), -1.0)
        }
        deleteSupplierPaymentsFor(draft.id)
        DocumentRepo.delete(draft.id)
    }
    DocumentRepo.byType(DocType.QUOTATION)
        .firstOrNull { it.linkedDocId == inv.id }
        ?.let {
            DocumentRepo.save(
                it.copy(status = Status.OPEN, linkedDocId = 0),
                LineRepo.forDoc(it.id)
            )
        }
}

fun deleteDocument(id: Long) {
    val doc = DocumentRepo.get(id) ?: return
    inTx {
        if (doc.type == DocType.INVOICE) deleteInvoice(doc)
        if (doc.type == DocType.PURCHASE) {
            if (doc.status == Status.COMPLETED) moveStock(LineRepo.forDoc(id), -1.0)
            deleteSupplierPaymentsFor(id)
        }
        DocumentRepo.delete(id)
    }
}

fun Context.confirmDeleteDocument(doc: Document, onDone: () -> Unit) {
    val reason = deleteBlockReason(doc)
    if (reason != null) {
        toast(reason)
        return
    }
    confirm("Delete", "Delete ${doc.number}?") {
        deleteDocument(doc.id)
        onDone()
    }
}