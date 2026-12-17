package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout

/** Category and option chips that filter the Items list. */
class ItemFilter(private val ctx: Context, private val onChange: () -> Unit) {

    private var categoryId = 0L
    private val picked = linkedMapOf<Long, Long>() // group id -> value id
    val view = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

    init { render() }

    /** Re-reads categories, groups and values (they may have been edited). */
    fun refresh() = render()

    /** Keeps only the items that match the chosen chips. */
    fun apply(items: List<Item>): List<Item> {
        if (categoryId == 0L) return items
        val inCat = ids("SELECT id FROM items WHERE category_id = ?", categoryId)
        val sets = picked.values.map {
            ids("SELECT item_id FROM item_options WHERE value_id = ?", it)
        }
        return items.filter { i -> i.id in inCat && sets.all { i.id in it } }
    }

    private fun ids(sql: String, arg: Long): Set<Long> =
        Db.db.rawQuery(sql, arrayOf(arg.toString())).mapAll { it.getLong(0) }.toSet()

    private fun caption(text: String): View {
        val v = ctx.label(text, 13f, AppTheme.textSub)
        v.setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), ctx.dp(2))
        return v
    }

    private fun padded(row: View): View = LinearLayout(ctx).apply {
        setPadding(ctx.dp(16), 0, ctx.dp(16), 0)
        addView(row)
    }

    private fun render() {
        view.removeAllViews()
        val cats = CategoryRepo.all()
        if (cats.isEmpty()) return
        if (cats.none { it.id == categoryId }) categoryId = 0L
        view.addView(caption("Filter by category"))
        view.addView(padded(ctx.chipRow(
            cats.map { it.name }, cats.indexOfFirst { it.id == categoryId }
        ) { i ->
            val id = cats[i].id
            categoryId = if (id == categoryId) 0L else id
            picked.clear()
            render()
            onChange()
        }))
        if (categoryId == 0L) {
            picked.clear()
            return
        }
        val groups = GroupRepo.forCategory(categoryId)
        picked.keys.retainAll(groups.map { it.id }.toSet())
        for (g in groups) {
            val vals = ValueRepo.forGroup(g.id)
            if (vals.isEmpty()) continue
            if (vals.none { it.id == picked[g.id] }) picked.remove(g.id)
            view.addView(caption(g.name))
            view.addView(padded(ctx.chipRow(
                vals.map { it.value }, vals.indexOfFirst { it.id == picked[g.id] }
            ) { i ->
                val v = vals[i].id
                if (picked[g.id] == v) picked.remove(g.id) else picked[g.id] = v
                render()
                onChange()
            }))
        }
    }
}