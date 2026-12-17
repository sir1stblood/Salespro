package com.example.salespro

/** Category, default supplier and chosen option values of one item. */
class ItemExtra(
    val categoryId: Long = 0,
    val supplierId: Long = 0,
    val valueIds: List<Long> = emptyList()
)

object ItemMeta {

    fun get(itemId: Long): ItemExtra {
        val id = arrayOf(itemId.toString())
        val row = Db.db.rawQuery(
            "SELECT category_id, default_supplier_id FROM items WHERE id = ?", id
        ).mapFirst { Pair(it.longOf("category_id"), it.longOf("default_supplier_id")) }
        val values = Db.db.rawQuery(
            "SELECT value_id FROM item_options WHERE item_id = ?", id
        ).mapAll { it.longOf("value_id") }
        return ItemExtra(row?.first ?: 0L, row?.second ?: 0L, values)
    }

    fun save(itemId: Long, e: ItemExtra) {
        inTx {
            Db.db.execSQL(
                "UPDATE items SET category_id = ?, default_supplier_id = ? " +
                    "WHERE id = ?",
                arrayOf<Any>(e.categoryId, e.supplierId, itemId)
            )
            Db.db.delete("item_options", "item_id = ?", arrayOf(itemId.toString()))
            e.valueIds.forEach {
                Db.db.execSQL(
                    "INSERT INTO item_options (item_id, value_id) VALUES (?, ?)",
                    arrayOf<Any>(itemId, it)
                )
            }
        }
    }

    /** Call when an item is deleted, so option counts stay correct. */
    fun clear(itemId: Long) {
        Db.db.delete("item_options", "item_id = ?", arrayOf(itemId.toString()))
    }
}