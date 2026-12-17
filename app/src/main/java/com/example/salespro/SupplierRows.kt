package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.Button

fun Context.purchaseRow(bill: Document, onChange: () -> Unit): View = card().apply {
    addView(label("Purchase ${bill.number}  •  ${dateText(bill.date)}", 14f, bold = true))
    if (bill.supplierInvNo.isNotEmpty()) {
        addView(label("Supplier bill: ${bill.supplierInvNo}", 13f, AppTheme.textSub))
    }
    addView(label("Total ${money(bill.total)}  |  Paid ${money(bill.paid)}", 13f, AppTheme.textSub))
    val dueColor = if (bill.due() > 0.004) 0xFFC62828.toInt() else 0xFF2E7D32.toInt()
    val state = if (bill.due() > 0.004) "Due " + money(bill.due()) else "Settled"
    addView(label(state, 13f, dueColor))
    if (bill.due() > 0.004) {
        addView(Button(context).apply {
            text = "Pay"
            setOnClickListener {
                askPayment("Pay for ${bill.number}", "Max " + money(bill.due()),
                    { a, n -> payForPurchase(bill.id, a, n) }, onChange)
            }
        })
    }
}

fun Context.supplierPaymentRow(p: Payment, onChange: () -> Unit): View = card().apply {
    addView(label("Paid  •  ${dateText(p.date)}", 14f, bold = true))
    addView(label("- " + money(p.amount), 16f, 0xFF2E7D32.toInt(), bold = true))
    if (p.note.isNotEmpty()) addView(label(p.note, 13f, AppTheme.textSub))
    addView(label("Hold to delete", 11f, AppTheme.textSub))
    setOnLongClickListener {
        AlertDialog.Builder(context)
            .setTitle("Delete this payment?")
            .setMessage("The purchase due will go back up by " + money(p.amount))
            .setPositiveButton("Delete") { _, _ -> deleteSupplierPayment(p); onChange() }
            .setNegativeButton("Cancel", null)
            .show()
        true
    }
}