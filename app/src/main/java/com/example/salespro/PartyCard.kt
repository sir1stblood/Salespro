package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.Button

fun Context.partyCard(
    p: Party,
    onClick: () -> Unit,
    onLedger: (() -> Unit)? = null
): View = card().apply {
    addView(label(p.name, 16f, bold = true))
    if (p.phone.isNotEmpty()) {
        addView(label("📞 " + p.phone, 13f, AppTheme.textSub))
    }
    if (p.address.isNotEmpty()) {
        addView(label("📍 " + p.address, 13f, AppTheme.textSub))
    }
    if (onLedger != null) {
        addView(Button(context).apply {
            text = "Ledger"
            setOnClickListener { onLedger() }
        })
    }
    setOnClickListener { onClick() }
}