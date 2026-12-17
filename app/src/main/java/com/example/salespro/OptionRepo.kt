package com.example.salespro

import android.content.ContentValues

data class ProductCategory(val id: Long, val name: String)
data class OptionGroup(val id: Long, val categoryId: Long, val name: String)
data class OptionValue(val id: Long, val groupId: Long, val value: String)

internal fun countRows(sql: String, vararg args: String): Int =
    Db.db.rawQuery(sql, arrayOf(*args)).use { c ->
        if (c.moveToFirst()) c.getInt(0) else 0
    }

object CategoryRepo {

    private fun exists(name: String, exceptId: Long): Boolean = countRows(
        "SELECT COUNT(*) FROM categories " +
            "WHERE LOWER(name) = LOWER(?) AND id <> ?",
        name, exceptId.toString()
    ) > 0

    fun all(): List<ProductCategory> = Db.db.query(
        "categories", null, null, null, null, null, "name COLLATE NOCASE"
    ).mapAll { ProductCategory(it.longOf("id"), it.strOf("name")) }

    fun add(name: String): Long {
        val n = name.trim()
        if (n.isEmpty() || exists(n, 0)) return 0
        val cv = ContentValues().apply { put("name", n) }
        return Db.db.insert("categories", null, cv)
    }

    fun rename(id: Long, name: String): Boolean {
        val n = name.trim()
        if (n.isEmpty() || exists(n, id)) return false
        val cv = ContentValues().apply { put("name", n) }
        Db.db.update("categories", cv, "id = ?", arrayOf(id.toString()))
        return true
    }

    fun itemCount(id: Long): Int = countRows(
        "SELECT COUNT(*) FROM items WHERE category_id = ?", id.toString()
    )

    fun delete(id: Long) {
        inTx {
            GroupRepo.forCategory(id).forEach { GroupRepo.delete(it.id) }
            Db.db.execSQL(
                "UPDATE items SET category_id = 0 WHERE category_id = ?",
                arrayOf<Any>(id)
            )
            Db.db.delete("categories", "id = ?", arrayOf(id.toString()))
        }
    }
}

object GroupRepo {

    private fun exists(catId: Long, name: String, exceptId: Long): Boolean =
        countRows(
            "SELECT COUNT(*) FROM option_groups WHERE category_id = ? " +
                "AND LOWER(name) = LOWER(?) AND id <> ?",
            catId.toString(), name, exceptId.toString()
        ) > 0

    fun forCategory(catId: Long): List<OptionGroup> = Db.db.query(
        "option_groups", null, "category_id = ?", arrayOf(catId.toString()),
        null, null, "id"
    ).mapAll {
        OptionGroup(it.longOf("id"), it.longOf("category_id"), it.strOf("name"))
    }

    fun add(catId: Long, name: String): Long {
        val n = name.trim()
        if (n.isEmpty() || exists(catId, n, 0)) return 0
        val cv = ContentValues().apply {
            put("category_id", catId)
            put("name", n)
        }
        return Db.db.insert("option_groups", null, cv)
    }

    fun rename(id: Long, name: String): Boolean {
        val n = name.trim()
        val catId = Db.db.query(
            "option_groups", null, "id = ?", arrayOf(id.toString()),
            null, null, null
        ).mapFirst { it.longOf("category_id") } ?: return false
        if (n.isEmpty() || exists(catId, n, id)) return false
        val cv = ContentValues().apply { put("name", n) }
        Db.db.update("option_groups", cv, "id = ?", arrayOf(id.toString()))
        return true
    }

    fun itemCount(id: Long): Int = countRows(
        "SELECT COUNT(DISTINCT io.item_id) FROM item_options io " +
            "JOIN option_values v ON v.id = io.value_id WHERE v.group_id = ?",
        id.toString()
    )

    fun delete(id: Long) {
        inTx {
            ValueRepo.forGroup(id).forEach { ValueRepo.delete(it.id) }
            Db.db.delete("option_groups", "id = ?", arrayOf(id.toString()))
        }
    }
}