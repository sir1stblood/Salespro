package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.view.WindowManager

/** Small dialog with one text box. Calls onOk with the trimmed text. */
fun Context.promptText(
    title: String,
    initial: String = "",
    onOk: (String) -> Unit
): AlertDialog {
    val field = input("Type here", initial, side = 20)
    val dialog = AlertDialog.Builder(this)
        .setTitle(title)
        .setView(field)
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
        .create()
    dialog.window?.setSoftInputMode(
        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
    )
    dialog.setOnShowListener {
        field.requestFocus()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = field.text.toString().trim()
            if (text.isEmpty()) {
                toast("Enter a name.")
            } else {
                dialog.dismiss()
                onOk(text)
            }
        }
    }
    dialog.show()
    return dialog
}