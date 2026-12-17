package com.example.salespro

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

private const val JOB_MULTI =
    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE

class JobForm(
    private val ctx: Context,
    private val existing: ServiceJob?,
    private val onClose: () -> Unit
) {
    private var customer: Party? = existing?.let { Customers.get(it.customerId) }
    private var status = existing?.status ?: JobStatus.RECEIVED
    private val bg = AppTheme.surface
    private val customerField =
        ctx.pickerField(customer?.name ?: "Tap to select customer") { chooseCustomer() }
    private val titleIn = ctx.input("Job title (e.g. Laptop repair)", existing?.title ?: "", bg = bg)
    private val notesIn = ctx.input("Notes", existing?.notes ?: "", JOB_MULTI, bg)
    private val statusRow = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val view: View = build()

    private fun drawStatus() {
        statusRow.removeAllViews()
        listOf(JobStatus.RECEIVED, JobStatus.IN_PROGRESS, JobStatus.COMPLETED).forEach { s ->
            val on = status == s
            val chip = ctx.label(
                jobStatusText(s), 13f, if (on) Color.WHITE else AppTheme.textSub, on
            )
            chip.gravity = Gravity.CENTER
            chip.setPadding(0, ctx.dp(10), 0, ctx.dp(10))
            chip.background = ctx.roundedBg(if (on) jobStatusColor(s) else AppTheme.surface, 12)
            chip.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                setMargins(ctx.dp(4), 0, ctx.dp(4), 0)
            }
            chip.setOnClickListener { status = s; drawStatus() }
            statusRow.addView(chip)
        }
    }

    private fun build(): View {
        drawStatus()
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, ctx.dp(32))
            addView(ctx.formHeader(if (existing == null) "New Job" else "Job") { onClose() })
            if (existing != null) {
                val info = ctx.label("Created ${dateText(existing.date)}", 13f, AppTheme.textSub)
                info.setPadding(ctx.dp(16), 0, ctx.dp(16), ctx.dp(4))
                addView(info)
            }
            addView(ctx.captioned("Customer", customerField))
            addView(ctx.captioned("Job title", titleIn))
            addView(ctx.captioned("Status", statusRow))
            addView(ctx.captioned("Notes", notesIn))
            addView(ctx.button("Save Job") { save() })
            existing?.let { e ->
                addView(ctx.button("Delete", AppTheme.danger) {
                    ctx.confirm("Delete", "Delete this job?") {
                        JobRepo.delete(e.id)
                        onClose()
                    }
                })
            }
        }
        return ScrollView(ctx).apply { addView(col) }
    }

    private fun chooseCustomer() {
        ctx.pickFrom("Select customer", Customers.all(), { it.name },
            "Add a customer first (Customers tab).") { p ->
            customer = p
            customerField.text = p.name
        }
    }

    private fun save() {
        val c = customer
        val title = titleIn.text.toString().trim()
        if (c == null) { ctx.toast("Select a customer first."); return }
        if (title.isEmpty()) { ctx.toast("Enter a job title."); return }
        val notes = notesIn.text.toString().trim()
        if (existing == null) {
            JobRepo.insert(ServiceJob(customerId = c.id, title = title, status = status, notes = notes))
        } else {
            JobRepo.update(existing.copy(customerId = c.id, title = title, status = status, notes = notes))
        }
        ctx.toast("Job saved")
        onClose()
    }
}