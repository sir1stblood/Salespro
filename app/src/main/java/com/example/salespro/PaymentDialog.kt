package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

/** onOk returns an error message or null. */
fun Context.askPayment(
    title: String,
    hint: String,
    onOk: (Double, String) -> String?,
    onDone: () -> Unit
) {
    val amount = EditText(this).apply {
        this.hint = hint
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    }
    val note = EditText(this).apply {
        this.hint = "Note (optional)"
        inputType = InputType.TYPE_CLASS_TEXT
    }
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), 0)
        addView(amount)
        addView(note)
    }
    val dialog = AlertDialog.Builder(this)
        .setTitle(title)
        .setView(box)
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
        .create()
    dialog.show()
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val err = onOk(amount.text.toString().toNum(), note.text.toString().trim())
        if (err == null) {
            dialog.dismiss()
            onDone()
        } else {
            Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
        }
    }
}