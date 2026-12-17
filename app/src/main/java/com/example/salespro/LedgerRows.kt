package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.Button

fun Context.invoiceRow(inv: Document, onChange: () -> Unit): View = card().apply {
    addView(label("Invoice ${inv.number}  •  ${dateText(inv.date)}", 14f, bold = true))
    addView(label("Total ${money(inv.total)}  |  Paid ${money(inv.paid)}", 13f, AppTheme.textSub))
    val dueColor = if (inv.due() > 0.004) 0xFFC62828.toInt() else 0xFF2E7D32.toInt()
    addView(label(inv.status + "  •  Due " + money(inv.due()), 13f, dueColor))
    if (inv.due() > 0.004) {
        addView(Button(context).apply {
            text = "Receive"
            setOnClickListener {
                askPayment("Receive for ${inv.number}", "Max " + money(inv.due()),
                    { a, n -> receiveForInvoice(inv.id, a, n) }, onChange)
            }
        })
    }
}

fun Context.paymentRow(p: Payment, onChange: () -> Unit): View = card().apply {
    addView(label("Payment  •  ${dateText(p.date)}", 14f, bold = true))
    addView(label("+ " + money(p.amount), 16f, 0xFF2E7D32.toInt(), bold = true))
    if (p.note.isNotEmpty()) addView(label(p.note, 13f, AppTheme.textSub))
    addView(label("Hold to delete", 11f, AppTheme.textSub))
    setOnLongClickListener {
        AlertDialog.Builder(context)
            .setTitle("Delete this payment?")
            .setMessage("The invoice due will go back up by " + money(p.amount))
            .setPositiveButton("Delete") { _, _ -> deletePayment(p); onChange() }
            .setNegativeButton("Cancel", null)
            .show()
        true
    }
}