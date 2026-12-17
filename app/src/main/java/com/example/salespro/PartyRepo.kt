package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

class PartyRepo(private val table: String) {

    private fun values(p: Party) = ContentValues().apply {
        put("name", p.name)
        put("phone", p.phone)
        put("address", p.address)
    }

    private fun read(c: Cursor) = Party(
        id = c.longOf("id"),
        name = c.strOf("name"),
        phone = c.strOf("phone"),
        address = c.strOf("address")
    )

    fun insert(p: Party): Long = Db.db.insert(table, null, values(p))

    fun update(p: Party) {
        Db.db.update(table, values(p), "id = ?", arrayOf(p.id.toString()))
    }

    fun delete(id: Long) {
        Db.db.delete(table, "id = ?", arrayOf(id.toString()))
    }

    fun get(id: Long): Party? = Db.db.query(
        table, null, "id = ?", arrayOf(id.toString()), null, null, null
    ).mapFirst { read(it) }

    fun all(): List<Party> = Db.db.query(
        table, null, null, null, null, null, "name COLLATE NOCASE"
    ).mapAll { read(it) }

    fun search(q: String): List<Party> {
        val like = "%$q%"
        return Db.db.query(
            table, null, "name LIKE ? OR phone LIKE ?", arrayOf(like, like),
            null, null, "name COLLATE NOCASE"
        ).mapAll { read(it) }
    }

    fun count(): Int = Db.db.rawQuery("SELECT COUNT(*) FROM $table", null)
        .mapFirst { it.getInt(0) } ?: 0
}

val Customers = PartyRepo("customers")
val Suppliers = PartyRepo("suppliers")