package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

class ItemsScreen(private val ctx: Context) {

    private var query = ""
    private val search = ctx.input("Search items", bg = AppTheme.surface, side = 16)
    private val addButton = ctx.button("+ Add Item") { openForm(null) }
    private val filter = ItemFilter(ctx) { refreshList() }
    private val list = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
    }

    val view: View = build()

    private fun build(): View {
        search.onTextChanged { query = it; refreshList() }
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, ctx.dp(8), 0, ctx.dp(24))
            val heading = ctx.label("Items", 22f, bold = true)
            heading.setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), ctx.dp(4))
            addView(heading)
            addView(search)
            addView(filter.view)
            addView(addButton)
            addView(list)
        }
        refreshList()
        return ScrollView(ctx).apply { addView(column) }
    }

    private fun refreshList() {
        list.removeAllViews()
        val q = query.trim()
        val found = if (q.isEmpty()) ItemRepo.all() else ItemRepo.search(q)
        val items = filter.apply(found)
        if (items.isEmpty()) {
            list.addView(ctx.placeholderCard("No items found."))
        }
        items.forEach { i -> list.addView(ctx.itemCard(i) { openForm(i) }) }
    }

    private fun openForm(i: Item?) {
        val title = if (i == null) "New Item" else "Edit Item"
        ctx.showItemForm(title, i, onSave = { item, extra ->
            val id = if (item.id == 0L) {
                ItemRepo.insert(item)
            } else {
                ItemRepo.update(item)
                item.id
            }
            ItemMeta.save(id, extra)
            filter.refresh()
            refreshList()
        }, onDelete = {
            if (i != null && inUse(i.id)) {
                ctx.toast("Cannot delete: used in documents.")
            } else {
                i?.let {
                    ItemRepo.delete(it.id)
                    ItemMeta.clear(it.id)
                }
                filter.refresh()
                refreshList()
            }
        })
    }

    private fun inUse(id: Long): Boolean = (Db.db.rawQuery(
        "SELECT COUNT(*) FROM document_lines WHERE item_id = ?",
        arrayOf(id.toString())
    ).mapFirst { it.getInt(0) } ?: 0) > 0
}

fun Context.itemsScreen(): View = ItemsScreen(this).view