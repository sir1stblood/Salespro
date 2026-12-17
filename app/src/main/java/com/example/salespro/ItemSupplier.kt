package com.example.salespro

import android.app.AlertDialog
import android.content.Context

private const val NONE_TEXT = "None (tap to choose)"

fun supplierLabel(id: Long): String =
    if (id == 0L) NONE_TEXT else Suppliers.get(id)?.name ?: NONE_TEXT

/** Shows the supplier list. Calls onPick with the supplier id (0 = none). */
fun Context.chooseSupplier(onPick: (Long) -> Unit) {
    val list = Suppliers.all()
    if (list.isEmpty()) {
        toast("No suppliers yet. Add one in Customers tab (Suppliers).")
        return
    }
    val names = (listOf("None") + list.map { it.name }).toTypedArray()
    AlertDialog.Builder(this)
        .setTitle("Default supplier")
        .setItems(names) { _, which ->
            onPick(if (which == 0) 0L else list[which - 1].id)
        }
        .show()
}