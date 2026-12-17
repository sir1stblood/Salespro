package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

object ItemRepo {

    private fun values(i: Item) = ContentValues().apply {
        put("name", i.name)
        put("type", i.type)
        put("unit", i.unit)
        put("stock", i.stock)
        put("sale_rate", i.saleRate)
        put("purchase_rate", i.purchaseRate)
    }

    private fun read(c: Cursor) = Item(
        id = c.longOf("id"),
        name = c.strOf("name"),
        type = c.strOf("type"),
        unit = c.strOf("unit"),
        stock = c.dblOf("stock"),
        saleRate = c.dblOf("sale_rate"),
        purchaseRate = c.dblOf("purchase_rate")
    )

    fun insert(i: Item): Long = Db.db.insert("items", null, values(i))

    fun update(i: Item) {
        Db.db.update("items", values(i), "id = ?", arrayOf(i.id.toString()))
    }

    fun delete(id: Long) {
        Db.db.delete("items", "id = ?", arrayOf(id.toString()))
    }

    fun get(id: Long): Item? = Db.db.query(
        "items", null, "id = ?", arrayOf(id.toString()), null, null, null
    ).mapFirst { read(it) }

    fun all(): List<Item> = Db.db.query(
        "items", null, null, null, null, null, "name COLLATE NOCASE"
    ).mapAll { read(it) }

    fun search(q: String): List<Item> = Db.db.query(
        "items", null, "name LIKE ?", arrayOf("%$q%"),
        null, null, "name COLLATE NOCASE"
    ).mapAll { read(it) }

    /** Changes stock of a PRODUCT only. Use a negative delta to reduce. */
    fun addStock(id: Long, delta: Double) {
        Db.db.execSQL(
            "UPDATE items SET stock = stock + ? WHERE id = ? AND type = 'PRODUCT'",
            arrayOf<Any>(delta, id)
        )
    }
}