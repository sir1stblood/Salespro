package com.example.salespro

import android.content.Context
import android.view.View

/** Card for the chosen combination: "Add" if it exists, "Create" if not. */
fun Context.comboCard(
    picker: ItemOptionsPicker,
    isSale: Boolean,
    isPurchase: Boolean,
    onPick: (Item) -> Unit
): View? {
    val cat = picker.categoryId
    val vals = picker.valueIds()
    if (!comboComplete(cat, vals)) return null
    val host = this
    val name = comboName(cat, vals)
    val item = findCombo(cat, vals)
    val box = card()
    box.addView(label(name, 16f, bold = true))
    if (item == null) {
        box.addView(label("This item does not exist.", 14f, AppTheme.danger))
        box.addView(button("Create item") {
            host.createItemDialog(name, cat, vals, false) { onPick(it) }
        })
        return box
    }
    val rate = if (isPurchase) item.purchaseRate else item.saleRate
    val low = isSale && item.stock <= 0
    val warn = if (low) "⚠ " else ""
    val color = if (low) AppTheme.danger else AppTheme.textSub
    box.addView(label(
        "${warn}Stock ${qty(item.stock)} ${item.unit}  •  Price ${money(rate)}",
        14f, color, true
    ))
    box.addView(button("Add", AppTheme.success) { onPick(item) })
    return box
}