package com.example.salespro

import android.app.Activity
import android.content.Intent

const val REQ_BACKUP = 71
const val REQ_RESTORE = 72
const val REQ_LOGO = 73

fun Activity.startBackup() {
    val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "application/octet-stream"
        putExtra(Intent.EXTRA_TITLE, backupFileName())
    }
    startActivityForResult(i, REQ_BACKUP)
}

fun Activity.startRestore() {
    val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "*/*"
    }
    startActivityForResult(i, REQ_RESTORE)
}

fun Activity.pickLogo() {
    val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "image/*"
    }
    startActivityForResult(i, REQ_LOGO)
}