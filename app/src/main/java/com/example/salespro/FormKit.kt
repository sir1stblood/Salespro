package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

fun Context.input(
    hintText: String,
    value: String = "",
    kind: Int = InputType.TYPE_CLASS_TEXT,
    bg: Int = AppTheme.background,
    side: Int = 0
): EditText = EditText(this).apply {
    hint = hintText
    setText(value)
    inputType = kind
    textSize = 15f
    setTextColor(AppTheme.textMain)
    setHintTextColor(AppTheme.textSub)
    background = roundedBg(bg, 12)
    setPadding(dp(14), dp(12), dp(14), dp(12))
    layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
        setMargins(dp(side), dp(6), dp(side), dp(6))
    }
}

fun Context.button(
    caption: String,
    color: Int = AppTheme.primary,
    onClick: () -> Unit
): TextView = label(caption, 15f, Color.WHITE, true).apply {
    gravity = Gravity.CENTER
    background = roundedBg(color, 12)
    setPadding(dp(16), dp(14), dp(16), dp(14))
    layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
        setMargins(dp(16), dp(8), dp(16), dp(8))
    }
    setOnClickListener { onClick() }
}

fun Context.formColumn(vararg views: View): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(4))
        views.forEach { addView(it) }
    }

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Context.confirm(title: String, message: String, onYes: () -> Unit) {
    AlertDialog.Builder(this)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton("Yes") { _, _ -> onYes() }
        .setNegativeButton("Cancel", null)
        .show()
}

fun EditText.onTextChanged(action: (String) -> Unit) {
    addTextChangedListener(object : TextWatcher {
        override fun afterTextChanged(s: Editable?) {
            action(s?.toString() ?: "")
        }
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
    })
}