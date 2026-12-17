package com.example.salespro

import android.content.Context
import android.net.Uri
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREFS = "salespro_prefs"
private const val LAST_BACKUP = "last_backup"

fun backupFileName(): String =
    "salespro-backup-" +
        SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".db"

fun Context.lastBackupText(): String {
    val t = getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(LAST_BACKUP, 0L)
    return if (t == 0L) "Never backed up" else "Last backup: " + dateText(t)
}

/** Copies the live database into the file the user picked. */
fun Context.writeBackup(uri: Uri): Boolean = try {
    Db.db.rawQuery("PRAGMA wal_checkpoint(FULL)", null).close()
    val out = contentResolver.openOutputStream(uri, "wt")
        ?: throw IllegalStateException("No output stream")
    out.use { o -> File(Db.db.path).inputStream().use { it.copyTo(o) } }
    getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putLong(LAST_BACKUP, System.currentTimeMillis()).apply()
    true
} catch (e: Exception) {
    false
}