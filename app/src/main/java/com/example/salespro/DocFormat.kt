package com.example.salespro

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun dateText(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))

fun docTitle(type: String): String = when (type) {
    DocType.QUOTATION -> "Quotation"
    DocType.INVOICE -> "Invoice"
    else -> "Purchase"
}

fun statusColor(status: String): Int = when (status) {
    Status.PAID, Status.COMPLETED -> AppTheme.success
    Status.UNPAID -> AppTheme.danger
    Status.PARTIAL -> AppTheme.warning
    else -> AppTheme.textSub
}

fun statusText(status: String): String =
    status.lowercase().replaceFirstChar { it.uppercase() }