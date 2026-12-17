package com.example.salespro

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

class PartiesScreen(private val ctx: Context) {

    private var customers = true
    private var query = ""
    private val repo: PartyRepo get() = if (customers) Customers else Suppliers
    private val noun: String get() = if (customers) "Customer" else "Supplier"

    private val tabs = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(ctx.dp(12), ctx.dp(4), ctx.dp(12), ctx.dp(4))
    }
    private val search = ctx.input(
        "Search by name or phone", bg = AppTheme.surface, side = 16
    )
    private val addButton = ctx.button("") { openForm(null) }
    private val list = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
    }

    val view: View = build()

    private fun build(): View {
        search.onTextChanged { query = it; refreshList() }
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, ctx.dp(8), 0, ctx.dp(24))
            val heading = ctx.label("Contacts", 22f, bold = true)
            heading.setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), ctx.dp(4))
            addView(heading)
            addView(tabs)
            addView(search)
            addView(addButton)
            addView(list)
        }
        refresh()
        return ScrollView(ctx).apply { addView(column) }
    }

    private fun drawTabs() {
        tabs.removeAllViews()
        listOf("Customers" to true, "Suppliers" to false).forEach { (name, isCust) ->
            val active = customers == isCust
            val tab = ctx.label(name, 14f, if (active) Color.WHITE else AppTheme.textSub, active)
            tab.gravity = Gravity.CENTER
            tab.setPadding(0, ctx.dp(10), 0, ctx.dp(10))
            tab.background = ctx.roundedBg(if (active) AppTheme.primary else AppTheme.surface, 12)
            tab.layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f).apply {
                setMargins(ctx.dp(4), 0, ctx.dp(4), 0)
            }
            tab.setOnClickListener {
                customers = isCust
                search.setText("")
                refresh()
            }
            tabs.addView(tab)
        }
    }

    private fun refresh() {
        drawTabs()
        addButton.text = "+ Add $noun"
        refreshList()
    }

    private fun refreshList() {
        list.removeAllViews()
        val q = query.trim()
        val items = if (q.isEmpty()) repo.all() else repo.search(q)
        if (items.isEmpty()) {
            list.addView(ctx.placeholderCard("No ${noun.lowercase()}s found."))
        }
        val isCust = customers
        items.forEach { p ->
            val ledger: () -> Unit = {
                val main = ctx as? MainActivity
                if (isCust) main?.openLedger(p) else main?.openSupplierLedger(p)
            }
            list.addView(ctx.partyCard(p, { openForm(p) }, ledger))
        }
    }

    private fun openForm(p: Party?) {
        val title = if (p == null) "New $noun" else "Edit $noun"
        ctx.showPartyForm(title, p, onSave = {
            if (it.id == 0L) repo.insert(it) else repo.update(it)
            refreshList()
        }, onDelete = {
            val reason = if (p == null) null else blockReason(p.id)
            if (reason != null) {
                ctx.toast(reason)
            } else {
                p?.let { repo.delete(it.id) }
                refreshList()
            }
        })
    }

    /** Why this contact cannot be deleted, or null when it can. */
    private fun blockReason(id: Long): String? {
        val types = if (customers) {
            listOf(DocType.QUOTATION, DocType.INVOICE)
        } else {
            listOf(DocType.PURCHASE)
        }
        if (types.any { DocumentRepo.byParty(it, id).isNotEmpty() }) {
            return "Cannot delete: this ${noun.lowercase()} has documents."
        }
        if (customers && JobRepo.all().any { it.customerId == id }) {
            return "Cannot delete: this customer has service jobs."
        }
        return null
    }
}