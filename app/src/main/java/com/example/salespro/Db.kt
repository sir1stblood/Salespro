package com.example.salespro

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

object Db {
    private lateinit var helper: DbHelper

    fun init(context: Context) {
        if (!::helper.isInitialized) {
            helper = DbHelper(context.applicationContext)
        }
    }

    val db: SQLiteDatabase get() = helper.writableDatabase

    fun tableCount(): Int = db.rawQuery(
        "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' " +
            "AND name NOT LIKE 'android_%' AND name NOT LIKE 'sqlite_%'",
        null
    ).mapFirst { it.getInt(0) } ?: 0
}

fun Cursor.strOf(col: String): String = getString(getColumnIndexOrThrow(col)) ?: ""
fun Cursor.longOf(col: String): Long = getLong(getColumnIndexOrThrow(col))
fun Cursor.dblOf(col: String): Double = getDouble(getColumnIndexOrThrow(col))

fun <T> Cursor.mapAll(read: (Cursor) -> T): List<T> = use {
    val out = ArrayList<T>()
    while (it.moveToNext()) out.add(read(it))
    out
}

fun <T> Cursor.mapFirst(read: (Cursor) -> T): T? = use {
    if (it.moveToFirst()) read(it) else null
}