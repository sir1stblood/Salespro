package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.FrameLayout

/** Customer ledger. Opened from a customer; onBack closes it. */
fun Context.ledgerView(customer: Party, onBack: () -> Unit): View {
    val frame = FrameLayout(this)
    lateinit var rebuild: () -> Unit
    rebuild = {
        val invoices = DocumentRepo.byParty(DocType.INVOICE, customer.id)
        val payments = PaymentRepo.forCustomer(customer.id)
        val balance = customerBalance(customer.id)
        val balColor = if (balance > 0.004) 0xFFC62828.toInt() else 0xFF2E7D32.toInt()

        val back = Button(this).apply { text = "← Back"; setOnClickListener { onBack() } }
        val receive = Button(this).apply {
            text = "Receive Payment"
            isEnabled = balance > 0.004
            setOnClickListener {
                askPayment("Receive Payment", "Max " + money(balance),
                    { a, n -> receiveForCustomer(customer.id, a, n) }, { rebuild() })
            }
        }
        val rows = (invoices.map { it.date to invoiceRow(it) { rebuild() } } +
                payments.map { it.date to paymentRow(it) { rebuild() } })
            .sortedByDescending { it.first }.map { it.second }

        val items = mutableListOf<View>(
            back,
            statCard("Balance Due", money(balance), balColor),
            receive
        )
        if (rows.isEmpty()) items.add(placeholderCard("No transactions yet"))
        items.addAll(rows)
        frame.removeAllViews()
        frame.addView(screen(customer.name, *items.toTypedArray()))
    }
    rebuild()
    return frame
}