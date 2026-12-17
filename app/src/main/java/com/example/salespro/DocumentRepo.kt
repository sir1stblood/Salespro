package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

object DocumentRepo {

    private fun values(d: Document) = ContentValues().apply {
        put("type", d.type)
        put("number", d.number)
        put("date", d.date)
        put("party_id", d.partyId)
        put("party_name", d.partyName)
        put("subtotal", d.subtotal)
        put("discount", d.discount)
        put("tax", d.tax)
        put("total", d.total)
        put("paid", d.paid)
        put("status", d.status)
        put("linked_doc_id", d.linkedDocId)
        put("profit_status", d.profitStatus)
        put("valid_until", d.validUntil)
        put("supplier_inv_no", d.supplierInvNo)
        put("notes", d.notes)
    }

    private fun read(c: Cursor) = Document(
        id = c.longOf("id"), type = c.strOf("type"),
        number = c.strOf("number"), date = c.longOf("date"),
        partyId = c.longOf("party_id"), partyName = c.strOf("party_name"),
        subtotal = c.dblOf("subtotal"), discount = c.dblOf("discount"),
        tax = c.dblOf("tax"), total = c.dblOf("total"),
        paid = c.dblOf("paid"), status = c.strOf("status"),
        linkedDocId = c.longOf("linked_doc_id"),
        profitStatus = c.strOf("profit_status"),
        validUntil = c.longOf("valid_until"),
        supplierInvNo = c.strOf("supplier_inv_no"),
        notes = c.strOf("notes")
    )

    /** Saves a document with its lines in one transaction. Returns its id. */
    fun save(d: Document, lines: List<DocumentLine>): Long {
        val db = Db.db
        db.beginTransaction()
        try {
            val id = if (d.id == 0L) {
                db.insert("documents", null, values(d))
            } else {
                db.update("documents", values(d), "id = ?", arrayOf(d.id.toString()))
                d.id
            }
            LineRepo.replace(id, lines)
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
        }
    }

    fun get(id: Long): Document? = one("id = ?", id.toString())

    /** The document whose linked_doc_id points to this one (e.g. purchase draft of an invoice). */
    fun linkedTo(docId: Long): Document? = one("linked_doc_id = ?", docId.toString())

    fun byType(type: String): List<Document> = list("type = ?", arrayOf(type))

    fun byParty(type: String, partyId: Long): List<Document> =
        list("type = ? AND party_id = ?", arrayOf(type, partyId.toString()))

    fun delete(id: Long) {
        LineRepo.deleteFor(id)
        Db.db.delete("documents", "id = ?", arrayOf(id.toString()))
    }

    fun nextNumber(type: String): String {
        val prefix = when (type) {
            DocType.QUOTATION -> "QUO"
            DocType.INVOICE -> "INV"
            else -> "PUR"
        }
        val max = Db.db.rawQuery(
            "SELECT number FROM documents WHERE type = ?", arrayOf(type)
        ).mapAll { it.getString(0) ?: "" }
            .maxOfOrNull { it.substringAfter("-", "0").toIntOrNull() ?: 0 } ?: 0
        return prefix + "-" + (max + 1).toString().padStart(4, '0')
    }

    private fun one(where: String, arg: String): Document? = Db.db.query(
        "documents", null, where, arrayOf(arg), null, null, null
    ).mapFirst { read(it) }

    private fun list(where: String, args: Array<String>): List<Document> = Db.db.query(
        "documents", null, where, args, null, null, "date DESC, id DESC"
    ).mapAll { read(it) }
}