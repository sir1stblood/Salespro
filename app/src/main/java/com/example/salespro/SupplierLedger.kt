package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.FrameLayout

/** Supplier ledger. Opened from a supplier; onBack closes it. */
fun Context.supplierLedgerView(supplier: Party, onBack: () -> Unit): View {
    val frame = FrameLayout(this)
    lateinit var rebuild: () -> Unit
    rebuild = {
        val bills = DocumentRepo.byParty(DocType.PURCHASE, supplier.id)
            .filter { it.status == Status.COMPLETED }
        val payments = SupplierPayRepo.forSupplier(supplier.id)
        val balance = supplierBalance(supplier.id)
        val balColor = if (balance > 0.004) 0xFFC62828.toInt() else 0xFF2E7D32.toInt()

        val back = Button(this).apply { text = "← Back"; setOnClickListener { onBack() } }
        val pay = Button(this).apply {
            text = "Pay Supplier"
            isEnabled = balance > 0.004
            setOnClickListener {
                askPayment("Pay Supplier", "Max " + money(balance),
                    { a, n -> payForSupplier(supplier.id, a, n) }, { rebuild() })
            }
        }
        val rows = (bills.map { it.date to purchaseRow(it) { rebuild() } } +
                payments.map { it.date to supplierPaymentRow(it) { rebuild() } })
            .sortedByDescending { it.first }.map { it.second }

        val items = mutableListOf<View>(
            back,
            statCard("You Owe", money(balance), balColor),
            pay
        )
        if (rows.isEmpty()) items.add(placeholderCard("No transactions yet"))
        items.addAll(rows)
        frame.removeAllViews()
        frame.addView(screen(supplier.name, *items.toTypedArray()))
    }
    rebuild()
    return frame
}