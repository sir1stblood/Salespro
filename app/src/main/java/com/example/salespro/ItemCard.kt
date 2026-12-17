package com.example.salespro

import android.content.Context
import android.view.View

fun Context.itemCard(i: Item, onClick: () -> Unit): View = card().apply {
    val isProduct = i.type == ItemType.PRODUCT
    val kind = if (isProduct) "Product" else "Service"
    addView(label(i.name, 16f, bold = true))
    addView(
        label(
            "$kind  •  Sale ${money(i.saleRate)}  •  Cost ${money(i.purchaseRate)}",
            13f, AppTheme.textSub
        )
    )
    if (isProduct) {
        val color = if (i.stock <= 0) AppTheme.danger else AppTheme.success
        addView(label("Stock: ${qty(i.stock)} ${i.unit}", 14f, color, true))
    }
    setOnClickListener { onClick() }
}