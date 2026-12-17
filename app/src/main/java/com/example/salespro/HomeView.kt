package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Calendar

private fun todayStart(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun Context.homeView(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(8), 0, dp(24))
    }
    val head = label("Dashboard", 22f, bold = true)
    head.setPadding(dp(16), dp(8), dp(16), dp(4))
    col.addView(head)

    val today = ReportData.summary(todayStart())
    val month = ReportData.summary(ReportData.monthStart())
    val invoices = DocumentRepo.byType(DocType.INVOICE)
    val unpaid = invoices.count { it.due() > 0.0 }
    val drafts = DocumentRepo.byType(DocType.PURCHASE)
        .count { it.status == Status.DRAFT }
    val low = ReportData.lowStock().size
    val received = JobRepo.countByStatus(JobStatus.RECEIVED)
    val working = JobRepo.countByStatus(JobStatus.IN_PROGRESS)
    val toPay = ReportData.payableBills()

    col.addView(statCard(
        "Today's Sales (${today.invoiceCount} invoices)",
        money(today.sales), AppTheme.textMain
    ))
    col.addView(statCard(
        "This Month Sales (${month.invoiceCount} invoices)",
        money(month.sales), AppTheme.textMain
    ))
    val pc = if (month.profit >= 0) AppTheme.success else AppTheme.danger
    col.addView(statCard("This Month Profit", money(month.profit), pc))
    col.addView(statCard(
        "Total Receivable", money(ReportData.receivables()), AppTheme.danger
    ))
    col.addView(statCard(
        "Total Payable (Suppliers)", money(ReportData.payables()), AppTheme.danger
    ))
    col.addView(statCard(
        "Running Service Jobs", (received + working).toString(), AppTheme.primary
    ))
    col.addView(button("Open Service Jobs") {
        (this as? MainActivity)?.openJobs()
    })

    col.addView(reportSection("Needs Attention"))
    col.addView(reportRow(
        "Unpaid / partial invoices", unpaid.toString(),
        if (unpaid > 0) AppTheme.danger else AppTheme.success
    ))
    col.addView(reportRow(
        "Supplier bills to pay", toPay.toString(),
        if (toPay > 0) AppTheme.danger else AppTheme.success
    ))
    col.addView(reportRow(
        "Purchase drafts to complete", drafts.toString(),
        if (drafts > 0) AppTheme.danger else AppTheme.success
    ))
    col.addView(reportRow(
        "Low stock items", low.toString(),
        if (low > 0) AppTheme.danger else AppTheme.success
    ))
    col.addView(reportRow(
        "Jobs received, not started", received.toString(),
        if (received > 0) AppTheme.danger else AppTheme.success
    ))
    if (month.pendingProfit > 0) {
        col.addView(reportRow(
            "Invoices with profit pending", month.pendingProfit.toString(),
            AppTheme.textSub
        ))
    }

    col.addView(reportSection("Settings & Data"))
    col.addView(button("Company Info") {
        (this as? MainActivity)?.openCompany()
    })
    val last = label(lastBackupText(), 13f, AppTheme.textSub)
    last.setPadding(dp(16), dp(8), dp(16), 0)
    col.addView(last)
    col.addView(button("Backup Data") {
        (this as? MainActivity)?.startBackup()
    })
    col.addView(button("Restore Data", AppTheme.danger) {
        (this as? MainActivity)?.startRestore()
    })
    return ScrollView(this).apply { addView(col) }
}