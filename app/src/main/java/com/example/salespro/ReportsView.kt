package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

fun Context.reportsView(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(8), 0, dp(24))
    }
    fillReports(col, true)
    return ScrollView(this).apply { addView(col) }
}

private fun Context.fillReports(col: LinearLayout, monthly: Boolean) {
    col.removeAllViews()
    val head = label("Reports", 22f, bold = true)
    head.setPadding(dp(16), dp(8), dp(16), dp(4))
    col.addView(head)
    col.addView(periodToggle(monthly) { fillReports(col, it) })

    val from = if (monthly) ReportData.monthStart() else 0L
    val s = ReportData.summary(from)
    col.addView(statCard(
        "Sales (${s.invoiceCount} invoices)", money(s.sales), AppTheme.textMain
    ))
    val pc = if (s.profit >= 0) AppTheme.success else AppTheme.danger
    col.addView(statCard("Profit", money(s.profit), pc))
    if (s.pendingProfit > 0) {
        val note = label(
            "${s.pendingProfit} invoice(s) profit pending", 13f, AppTheme.textSub
        )
        note.setPadding(dp(16), 0, dp(16), 0)
        col.addView(note)
    }
    col.addView(statCard(
        "Total Receivable (all time)", money(ReportData.receivables()),
        AppTheme.danger
    ))

    col.addView(reportSection("Top Customers Due"))
    val dues = ReportData.topDue()
    if (dues.isEmpty()) col.addView(placeholderCard("No dues"))
    dues.forEach {
        col.addView(reportRow(it.name, money(it.due), AppTheme.danger))
    }

    col.addView(reportSection("Low Stock (${qty(ReportData.LOW_STOCK_LIMIT)} or less)"))
    val low = ReportData.lowStock()
    if (low.isEmpty()) col.addView(placeholderCard("All stock levels are fine"))
    low.forEach {
        col.addView(reportRow(it.name, "${qty(it.stock)} ${it.unit}", AppTheme.danger))
    }
}