package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.view.View

/**
 * Generic Save / Cancel (/ Delete) dialog.
 * onSave returns true when the data is valid and the dialog may close.
 */
fun Context.showFormDialog(
    title: String,
    content: View,
    deletable: Boolean,
    deleteMessage: String,
    onSave: () -> Boolean,
    onDelete: () -> Unit
) {
    val builder = AlertDialog.Builder(this)
        .setTitle(title)
        .setView(content)
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
    if (deletable) builder.setNeutralButton("Delete", null)
    val dialog = builder.create()

    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (onSave()) dialog.dismiss()
        }
        val del = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
        del?.setTextColor(AppTheme.danger)
        del?.setOnClickListener {
            confirm("Delete", deleteMessage) {
                onDelete()
                dialog.dismiss()
            }
        }
    }
    dialog.show()
}