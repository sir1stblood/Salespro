package com.example.salespro

import android.content.Context

private const val DAY = 86400000L

fun validDays(d: Document?): String =
    if (d == null || d.validUntil == 0L) "15"
    else ((d.validUntil - d.date) / DAY).toString()

fun DocDraft.toDocument(
    type: String,
    existing: Document?,
    party: Party,
    validDays: Int,
    supplierInvNo: String,
    notes: String
): Document {
    val date = existing?.date ?: System.currentTimeMillis()
    val isInvoice = type == DocType.INVOICE
    val status = when {
        isInvoice && paid <= 0.0 -> Status.UNPAID
        isInvoice && paid >= total -> Status.PAID
        isInvoice -> Status.PARTIAL
        type == DocType.PURCHASE -> existing?.status ?: Status.DRAFT
        else -> existing?.status ?: Status.OPEN
    }
    return Document(
        id = existing?.id ?: 0L,
        type = type,
        number = existing?.number ?: DocumentRepo.nextNumber(type),
        date = date,
        partyId = party.id,
        partyName = party.name,
        subtotal = subtotal,
        discount = discount,
        tax = tax,
        total = total,
        paid = if (isInvoice) paid else 0.0,
        status = status,
        linkedDocId = existing?.linkedDocId ?: 0L,
        profitStatus = existing?.profitStatus ?: ProfitStatus.NONE,
        validUntil = if (type == DocType.QUOTATION) date + validDays * DAY else 0L,
        supplierInvNo = supplierInvNo,
        notes = notes
    )
}

/** Validates and saves. Returns the document id, or 0 when not saved. */
fun Context.trySaveDoc(
    type: String,
    existing: Document?,
    party: Party?,
    draft: DocDraft,
    validDays: Int,
    supplierInvNo: String,
    notes: String,
    quiet: Boolean = false
): Long {
    val noun = if (type == DocType.PURCHASE) "supplier" else "customer"
    if (party == null) {
        toast("Select a $noun first.")
        return 0L
    }
    if (draft.lines.isEmpty()) {
        toast("Add at least one item.")
        return 0L
    }
    if (draft.lines.any { it.qty <= 0.0 }) {
        toast("Quantity must be more than 0.")
        return 0L
    }
    val doc = draft.toDocument(type, existing, party, validDays, supplierInvNo, notes)
    if (type == DocType.INVOICE) {
        val block = invoiceEditBlock(doc)
        if (block != null) {
            toast(block)
            return 0L
        }
    }
    val id = saveDocument(doc, draft.lines.map { it.toLine() })
    if (!quiet) toast("${docTitle(type)} ${doc.number} saved")
    return id
}

/** Old signature, kept so other callers still compile. */
fun Context.trySaveDocument(
    type: String,
    existing: Document?,
    party: Party?,
    draft: DocDraft,
    validDays: Int,
    supplierInvNo: String,
    notes: String
): Boolean = trySaveDoc(type, existing, party, draft, validDays, supplierInvNo, notes) != 0L