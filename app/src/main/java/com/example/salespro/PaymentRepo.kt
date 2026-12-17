package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

object PaymentRepo {

    private fun read(c: Cursor) = Payment(
        id = c.longOf("id"),
        customerId = c.longOf("customer_id"),
        docId = c.longOf("doc_id"),
        amount = c.dblOf("amount"),
        date = c.longOf("date"),
        note = c.strOf("note")
    )

    fun insert(p: Payment): Long {
        val cv = ContentValues().apply {
            put("customer_id", p.customerId)
            put("doc_id", p.docId)
            put("amount", p.amount)
            put("date", p.date)
            put("note", p.note)
        }
        return Db.db.insert("payments", null, cv)
    }

    fun delete(id: Long) {
        Db.db.delete("payments", "id = ?", arrayOf(id.toString()))
    }

    fun forCustomer(customerId: Long): List<Payment> = Db.db.query(
        "payments", null, "customer_id = ?", arrayOf(customerId.toString()),
        null, null, "date DESC, id DESC"
    ).mapAll { read(it) }

    fun forDoc(docId: Long): List<Payment> = Db.db.query(
        "payments", null, "doc_id = ?", arrayOf(docId.toString()),
        null, null, "date DESC, id DESC"
    ).mapAll { read(it) }

    fun totalForCustomer(customerId: Long): Double = sum("customer_id", customerId)

    fun totalForDoc(docId: Long): Double = sum("doc_id", docId)

    private fun sum(column: String, id: Long): Double = Db.db.rawQuery(
        "SELECT IFNULL(SUM(amount), 0) FROM payments WHERE $column = ?",
        arrayOf(id.toString())
    ).mapFirst { it.getDouble(0) } ?: 0.0
}