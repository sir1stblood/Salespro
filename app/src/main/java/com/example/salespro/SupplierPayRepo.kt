package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

/** Supplier payments. Payment.customerId holds the SUPPLIER id here. */
object SupplierPayRepo {

    private fun read(c: Cursor) = Payment(
        id = c.longOf("id"),
        customerId = c.longOf("supplier_id"),
        docId = c.longOf("doc_id"),
        amount = c.dblOf("amount"),
        date = c.longOf("date"),
        note = c.strOf("note")
    )

    fun insert(p: Payment): Long {
        val cv = ContentValues().apply {
            put("supplier_id", p.customerId)
            put("doc_id", p.docId)
            put("amount", p.amount)
            put("date", p.date)
            put("note", p.note)
        }
        return Db.db.insert("supplier_payments", null, cv)
    }

    fun delete(id: Long) {
        Db.db.delete("supplier_payments", "id = ?", arrayOf(id.toString()))
    }

    fun forSupplier(supplierId: Long): List<Payment> = Db.db.query(
        "supplier_payments", null, "supplier_id = ?",
        arrayOf(supplierId.toString()), null, null, "date DESC, id DESC"
    ).mapAll { read(it) }

    fun forDoc(docId: Long): List<Payment> = Db.db.query(
        "supplier_payments", null, "doc_id = ?",
        arrayOf(docId.toString()), null, null, "date DESC, id DESC"
    ).mapAll { read(it) }
}