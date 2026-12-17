package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

object LineRepo {

    private fun values(docId: Long, l: DocumentLine) = ContentValues().apply {
        put("doc_id", docId)
        put("item_id", l.itemId)
        put("description", l.description)
        put("qty", l.qty)
        put("rate", l.rate)
        put("purchase_rate", l.purchaseRate)
    }

    private fun read(c: Cursor) = DocumentLine(
        id = c.longOf("id"),
        docId = c.longOf("doc_id"),
        itemId = c.longOf("item_id"),
        description = c.strOf("description"),
        qty = c.dblOf("qty"),
        rate = c.dblOf("rate"),
        purchaseRate = c.dblOf("purchase_rate")
    )

    fun forDoc(docId: Long): List<DocumentLine> = Db.db.query(
        "document_lines", null, "doc_id = ?", arrayOf(docId.toString()),
        null, null, "id"
    ).mapAll { read(it) }

    /** Replaces all lines of a document with the given list. */
    fun replace(docId: Long, lines: List<DocumentLine>) {
        deleteFor(docId)
        lines.forEach { Db.db.insert("document_lines", null, values(docId, it)) }
    }

    fun deleteFor(docId: Long) {
        Db.db.delete("document_lines", "doc_id = ?", arrayOf(docId.toString()))
    }
}