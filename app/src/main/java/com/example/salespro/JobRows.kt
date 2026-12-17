package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.Button

fun jobStatusText(s: String): String = when (s) {
    JobStatus.RECEIVED -> "Received"
    JobStatus.IN_PROGRESS -> "In Progress"
    else -> "Completed"
}

fun jobStatusColor(s: String): Int = when (s) {
    JobStatus.RECEIVED -> 0xFF1565C0.toInt()
    JobStatus.IN_PROGRESS -> 0xFFEF6C00.toInt()
    else -> 0xFF2E7D32.toInt()
}

fun Context.jobRow(
    j: ServiceJob,
    onClick: () -> Unit,
    onChange: () -> Unit
): View = card().apply {
    addView(label(j.title, 16f, bold = true))
    val who = Customers.get(j.customerId)?.name ?: "Deleted customer"
    addView(label(who, 13f, AppTheme.textSub))
    addView(label(
        jobStatusText(j.status) + "  •  " + dateText(j.date),
        13f, jobStatusColor(j.status), bold = true
    ))
    val next = when (j.status) {
        JobStatus.RECEIVED -> JobStatus.IN_PROGRESS
        JobStatus.IN_PROGRESS -> JobStatus.COMPLETED
        else -> null
    }
    if (next != null) {
        addView(Button(context).apply {
            text = "Move to " + jobStatusText(next)
            setOnClickListener {
                JobRepo.update(j.copy(status = next))
                onChange()
            }
        })
    }
    setOnClickListener { onClick() }
}