package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

class DocumentsScreen(private val ctx: Context) {

    private val types = listOf(DocType.QUOTATION, DocType.INVOICE, DocType.PURCHASE)
    private var type = DocType.INVOICE
    private val frame = FrameLayout(ctx)
    private val list = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
    }
    private val addButton = ctx.button("") { openForm(null) }
    private val tabs = Segmented(
        ctx, listOf("Quotation", "Invoice", "Purchase"), 1, AppTheme.surface
    ) {
        type = types[it]
        refresh()
    }

    private val listPage: View = ScrollView(ctx).apply {
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, ctx.dp(8), 0, ctx.dp(24))
            val heading = ctx.label("Documents", 22f, bold = true)
            heading.setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), ctx.dp(4))
            addView(heading)
            val tabsRow = LinearLayout(ctx).apply {
                setPadding(ctx.dp(12), 0, ctx.dp(12), 0)
                addView(tabs.view)
            }
            addView(tabsRow)
            addView(addButton)
            addView(list)
        }
        addView(column)
    }

    val view: View = frame

    init {
        showList()
    }

    private fun showList() {
        Back.handler = null
        frame.removeAllViews()
        frame.addView(listPage)
        refresh()
    }

    private fun refresh() {
        addButton.text = "+ New ${docTitle(type)}"
        list.removeAllViews()
        val docs = DocumentRepo.byType(type)
        if (docs.isEmpty()) {
            list.addView(ctx.placeholderCard("No ${docTitle(type).lowercase()}s yet."))
        }
        docs.forEach { d -> list.addView(ctx.docCard(d) { openForm(d) }) }
    }

    private fun openForm(d: Document?) {
        val form = DocumentForm(ctx, type, d) { showList() }
        frame.removeAllViews()
        frame.addView(form.view)
        Back.handler = {
            showList()
            true
        }
    }
}

fun Context.documentsScreen(): View = DocumentsScreen(this).view