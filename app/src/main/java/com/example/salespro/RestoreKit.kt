package com.example.salespro

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import java.io.File

private val NEEDED = listOf(
    "customers", "suppliers", "items", "documents",
    "document_lines", "payments", "service_jobs"
)

private fun Context.tempFile() = File(cacheDir, "restore.db")

/** Copies the picked file to a temp file and checks it. Null = OK, else error text. */
fun Context.checkRestoreFile(uri: Uri): String? {
    val tmp = tempFile()
    try {
        val input = contentResolver.openInputStream(uri) ?: return "Cannot open the file"
        input.use { i -> tmp.outputStream().use { i.copyTo(it) } }
        val test = SQLiteDatabase.openDatabase(
            tmp.path, null, SQLiteDatabase.OPEN_READONLY
        )
        try {
            val names = mutableListOf<String>()
            val c = test.rawQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table'", null
            )
            while (c.moveToNext()) names.add(c.getString(0))
            c.close()
            if (!NEEDED.all { it in names }) {
                tmp.delete()
                return "This is not a SalesPro backup"
            }
            if (test.version > Db.db.version) {
                tmp.delete()
                return "This backup is from a newer app version"
            }
        } finally {
            test.close()
        }
        return null
    } catch (e: Exception) {
        tmp.delete()
        return "This is not a SalesPro backup"
    }
}

/** True when the database was replaced (the app must then close). */
private fun Context.applyRestore(): Boolean {
    val tmp = tempFile()
    val target = File(Db.db.path)
    val staged = File(target.path + ".restore")
    try {
        tmp.inputStream().use { i -> staged.outputStream().use { i.copyTo(it) } }
        if (staged.length() != tmp.length()) {
            staged.delete()
            return false
        }
    } catch (e: Exception) {
        staged.delete()
        return false
    }
    Db.db.close()
    listOf("-wal", "-shm", "-journal").forEach { File(target.path + it).delete() }
    if (!staged.renameTo(target)) {
        staged.copyTo(target, overwrite = true)
        staged.delete()
    }
    tmp.delete()
    return true
}

fun Activity.confirmRestore(uri: Uri) {
    val error = checkRestoreFile(uri)
    if (error != null) {
        toast(error)
        return
    }
    confirm(
        "Restore",
        "Replace ALL current data with this backup? " +
            "Current data will be lost. The app will close afterwards."
    ) {
        if (!applyRestore()) {
            toast("Restore failed. Nothing was changed.")
        } else {
            AlertDialog.Builder(this)
                .setMessage("Restore done. The app will close. Open it again.")
                .setCancelable(false)
                .setPositiveButton("OK") { _, _ ->
                    finishAffinity()
                    android.os.Process.killProcess(android.os.Process.myPid())
                }
                .show()
        }
    }
}