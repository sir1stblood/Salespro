package com.example.salespro

import android.app.AlertDialog
import android.content.Context

/** Shows a simple list dialog and returns the chosen option. */
fun <T> Context.pickFrom(
    title: String,
    options: List<T>,
    describe: (T) -> String,
    emptyMessage: String,
    onPick: (T) -> Unit
) {
    if (options.isEmpty()) {
        toast(emptyMessage)
        return
    }
    AlertDialog.Builder(this)
        .setTitle(title)
        .setItems(options.map(describe).toTypedArray()) { _, which ->
            onPick(options[which])
        }
        .setNegativeButton("Cancel", null)
        .show()
}

fun itemPickLabel(i: Item, warnLow: Boolean): String = when {
    i.type == ItemType.SERVICE -> "${i.name}  •  Service"
    warnLow && i.stock <= 0 -> "⚠ ${i.name}  •  Stock ${qty(i.stock)} ${i.unit}"
    else -> "${i.name}  •  Stock ${qty(i.stock)} ${i.unit}"
}