package com.example.salespro

import android.content.ContentValues
import android.database.Cursor

object JobRepo {

    private fun values(j: ServiceJob) = ContentValues().apply {
        put("customer_id", j.customerId)
        put("title", j.title)
        put("status", j.status)
        put("date", j.date)
        put("notes", j.notes)
    }

    private fun read(c: Cursor) = ServiceJob(
        id = c.longOf("id"),
        customerId = c.longOf("customer_id"),
        title = c.strOf("title"),
        status = c.strOf("status"),
        date = c.longOf("date"),
        notes = c.strOf("notes")
    )

    fun insert(j: ServiceJob): Long = Db.db.insert("service_jobs", null, values(j))

    fun update(j: ServiceJob) {
        Db.db.update("service_jobs", values(j), "id = ?", arrayOf(j.id.toString()))
    }

    fun delete(id: Long) {
        Db.db.delete("service_jobs", "id = ?", arrayOf(id.toString()))
    }

    fun get(id: Long): ServiceJob? = Db.db.query(
        "service_jobs", null, "id = ?", arrayOf(id.toString()), null, null, null
    ).mapFirst { read(it) }

    fun all(): List<ServiceJob> = Db.db.query(
        "service_jobs", null, null, null, null, null, "date DESC, id DESC"
    ).mapAll { read(it) }

    fun countByStatus(status: String): Int = Db.db.rawQuery(
        "SELECT COUNT(*) FROM service_jobs WHERE status = ?", arrayOf(status)
    ).mapFirst { it.getInt(0) } ?: 0
}