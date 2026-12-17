package com.example.salespro

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout

private fun Context.filterBar(current: String, onPick: (String) -> Unit): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(12), dp(4), dp(12), dp(4))
        listOf(
            "" to "All",
            JobStatus.RECEIVED to "Received",
            JobStatus.IN_PROGRESS to "In Progress",
            JobStatus.COMPLETED to "Completed"
        ).forEach { (value, name) ->
            val on = current == value
            val tab = label(name, 12f, if (on) Color.WHITE else AppTheme.textSub, on)
            tab.gravity = Gravity.CENTER
            tab.setPadding(0, dp(10), 0, dp(10))
            tab.background = roundedBg(if (on) AppTheme.primary else AppTheme.surface, 12)
            tab.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
            tab.setOnClickListener { onPick(value) }
            addView(tab)
        }
    }

private fun Context.listPage(
    filter: String,
    onFilter: (String) -> Unit,
    onBack: () -> Unit,
    onOpen: (ServiceJob?) -> Unit
): View {
    val jobs = JobRepo.all().filter { filter.isEmpty() || it.status == filter }
    val back = Button(this).apply { text = "← Back"; setOnClickListener { onBack() } }
    val items = mutableListOf<View>(
        back, filterBar(filter, onFilter), button("+ New Job") { onOpen(null) }
    )
    if (jobs.isEmpty()) items.add(placeholderCard("No jobs here."))
    jobs.forEach { j ->
        items.add(jobRow(j, { onOpen(j) }, { onFilter(filter) }))
    }
    return screen("Service Jobs", *items.toTypedArray())
}

/** Service jobs list and form. onBack leaves this screen. */
fun Context.jobsView(onBack: () -> Unit): View {
    val holder = FrameLayout(this)
    var filter = ""
    lateinit var showList: () -> Unit
    val openForm = { j: ServiceJob? ->
        Back.handler = { showList(); true }
        holder.removeAllViews()
        holder.addView(JobForm(this, j) { showList() }.view)
    }
    showList = {
        Back.handler = { onBack(); true }
        holder.removeAllViews()
        holder.addView(listPage(filter, { filter = it; showList() }, onBack, openForm))
    }
    showList()
    return holder
}