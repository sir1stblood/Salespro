package com.example.salespro

import android.content.ContentValues

object ValueRepo {

    private fun exists(groupId: Long, value: String, exceptId: Long): Boolean =
        countRows(
            "SELECT COUNT(*) FROM option_values WHERE group_id = ? " +
                "AND LOWER(value) = LOWER(?) AND id <> ?",
            groupId.toString(), value, exceptId.toString()
        ) > 0

    fun forGroup(groupId: Long): List<OptionValue> = Db.db.query(
        "option_values", null, "group_id = ?", arrayOf(groupId.toString()),
        null, null, "id"
    ).mapAll {
        OptionValue(it.longOf("id"), it.longOf("group_id"), it.strOf("value"))
    }

    fun add(groupId: Long, value: String): Long {
        val v = value.trim()
        if (v.isEmpty() || exists(groupId, v, 0)) return 0
        val cv = ContentValues().apply {
            put("group_id", groupId)
            put("value", v)
        }
        return Db.db.insert("option_values", null, cv)
    }

    fun rename(id: Long, value: String): Boolean {
        val v = value.trim()
        val groupId = Db.db.query(
            "option_values", null, "id = ?", arrayOf(id.toString()),
            null, null, null
        ).mapFirst { it.longOf("group_id") } ?: return false
        if (v.isEmpty() || exists(groupId, v, id)) return false
        val cv = ContentValues().apply { put("value", v) }
        Db.db.update("option_values", cv, "id = ?", arrayOf(id.toString()))
        return true
    }

    fun itemCount(id: Long): Int = countRows(
        "SELECT COUNT(*) FROM item_options WHERE value_id = ?", id.toString()
    )

    fun delete(id: Long) {
        inTx {
            Db.db.delete("item_options", "value_id = ?", arrayOf(id.toString()))
            Db.db.delete("option_values", "id = ?", arrayOf(id.toString()))
        }
    }
}