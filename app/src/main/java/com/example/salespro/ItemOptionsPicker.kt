package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout

/** Category / group / value chips with "+ New" and long-press Rename/Delete. */
class ItemOptionsPicker(
    private val ctx: Context,
    startCat: Long,
    startValues: List<Long>,
    private val onChange: (String) -> Unit
) {
    var categoryId = startCat
        private set
    private val picked = linkedMapOf<Long, Long>() // group id -> value id
    val view = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

    init {
        GroupRepo.forCategory(startCat).forEach { g ->
            ValueRepo.forGroup(g.id).firstOrNull { it.id in startValues }
                ?.let { picked[g.id] = it.id }
        }
        render()
    }

    fun valueIds(): List<Long> = picked.values.toList()

    fun autoName(): String = comboName(categoryId, picked.values)

    private fun changed() {
        render()
        onChange(autoName())
    }

    private fun selectCategory(id: Long) {
        categoryId = if (id == categoryId) 0L else id
        picked.clear()
        changed()
    }

    private fun selectValue(gid: Long, vid: Long) {
        if (picked[gid] == vid) {
            picked.remove(gid)
        } else {
            picked[gid] = vid
        }
        changed()
    }

    private fun caption(g: OptionGroup): View {
        val v = ctx.label(g.name, 13f, AppTheme.textSub)
        v.setPadding(0, ctx.dp(10), 0, ctx.dp(4))
        v.setOnLongClickListener {
            ctx.groupMenu(g) { gone ->
                if (gone) picked.remove(g.id)
                changed()
            }
            true
        }
        return v
    }

    private fun render() {
        view.removeAllViews()
        val cats = CategoryRepo.all()
        view.addView(ctx.chipRow(
            cats.map { it.name }, cats.indexOfFirst { it.id == categoryId },
            onLong = { i ->
                ctx.categoryMenu(cats[i]) { gone ->
                    if (gone && categoryId == cats[i].id) {
                        categoryId = 0L
                        picked.clear()
                    }
                    changed()
                }
            },
            onNew = {
                ctx.newCategory { id ->
                    categoryId = id
                    picked.clear()
                    changed()
                }
            }
        ) { i -> selectCategory(cats[i].id) })
        if (categoryId == 0L) return
        for (g in GroupRepo.forCategory(categoryId)) {
            val vals = ValueRepo.forGroup(g.id)
            view.addView(caption(g))
            view.addView(ctx.chipRow(
                vals.map { it.value }, vals.indexOfFirst { it.id == picked[g.id] },
                onLong = { i ->
                    ctx.valueMenu(vals[i]) { gone ->
                        if (gone) picked.values.remove(vals[i].id)
                        changed()
                    }
                },
                onNew = {
                    ctx.newValue(g) { id ->
                        picked[g.id] = id
                        changed()
                    }
                }
            ) { i -> selectValue(g.id, vals[i].id) })
        }
        view.addView(ctx.chipRow(
            emptyList(), -1,
            onNew = { ctx.newGroup(categoryId) { render() } },
            newText = "+ New group"
        ) { })
    }
}

/** "Camera - Hikvision 2MP": category name, then chosen values in group order. */
fun comboName(catId: Long, valueIds: Collection<Long>): String {
    val cat = CategoryRepo.all().firstOrNull { it.id == catId } ?: return ""
    val parts = GroupRepo.forCategory(cat.id).mapNotNull { g ->
        ValueRepo.forGroup(g.id).firstOrNull { it.id in valueIds }?.value
    }
    return if (parts.isEmpty()) cat.name else cat.name + " - " + parts.joinToString(" ")
}