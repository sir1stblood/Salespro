package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.text.InputType

private const val WORDS = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
private const val SENTENCE = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES

/** Add/Edit dialog shared by customers and suppliers. */
fun Context.showPartyForm(
    title: String,
    existing: Party?,
    onSave: (Party) -> Unit,
    onDelete: () -> Unit
) {
    val name = input("Name", existing?.name ?: "", WORDS)
    val phone = input("Phone", existing?.phone ?: "", InputType.TYPE_CLASS_PHONE)
    val address = input("Address", existing?.address ?: "", SENTENCE)

    val builder = AlertDialog.Builder(this)
        .setTitle(title)
        .setView(formColumn(name, phone, address))
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
    if (existing != null) builder.setNeutralButton("Delete", null)
    val dialog = builder.create()

    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val n = name.text.toString().trim()
            if (n.isEmpty()) {
                name.error = "Name is required"
                return@setOnClickListener
            }
            onSave(
                Party(
                    existing?.id ?: 0L, n,
                    phone.text.toString().trim(),
                    address.text.toString().trim()
                )
            )
            dialog.dismiss()
        }
        val del = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
        del?.setTextColor(AppTheme.danger)
        del?.setOnClickListener {
            confirm("Delete", "Delete ${existing?.name}?") {
                onDelete()
                dialog.dismiss()
            }
        }
    }
    dialog.show()
}