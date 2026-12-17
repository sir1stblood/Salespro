package com.example.salespro

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/** Add-line screen: search on top, category chips, combination card. */
fun Context.addLineView(
    isSale: Boolean,
    isPurchase: Boolean,
    onBack: () -> Unit,
    onPick: (Item) -> Unit
): View {
    val host = this
    val results = LinearLayout(host).apply { orientation = LinearLayout.VERTICAL }
    val combo = LinearLayout(host).apply { orientation = LinearLayout.VERTICAL }
    lateinit var picker: ItemOptionsPicker

    fun refreshCombo() {
        combo.removeAllViews()
        host.comboCard(picker, isSale, isPurchase, onPick)?.let { combo.addView(it) }
    }

    fun showResults(q: String) {
        results.removeAllViews()
        val text = q.trim()
        if (text.isEmpty()) return
        val found = searchItems(text)
        if (found.isEmpty()) {
            val box = host.card()
            box.addView(host.label("No item matches \"$text\".", 14f, AppTheme.textSub))
            box.addView(host.button("Create \"$text\"") {
                host.createItemDialog(text, 0L, emptyList(), true) { onPick(it) }
            })
            results.addView(box)
        }
        found.take(20).forEach { i -> results.addView(host.itemCard(i) { onPick(i) }) }
    }

    picker = ItemOptionsPicker(host, 0L, emptyList()) { refreshCombo() }
    val search = host.input("Search item (e.g. hik 2mp)", bg = AppTheme.surface, side = 16)
    search.onTextChanged { showResults(it) }

    val col = LinearLayout(host).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, 0, 0, dp(32))
        addView(formHeader("Add Item") { onBack() })
        addView(search)
        addView(results)
        addView(captioned("Category & options", picker.view))
        addView(combo)
    }
    return ScrollView(host).apply { addView(col) }
}
