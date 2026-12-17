package com.example.salespro

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.widget.LinearLayout

private const val DEC =
    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

/** Asks for the rates, saves a new item (stock 0) and returns it. */
fun Context.createItemDialog(
    name: String,
    catId: Long,
    valueIds: List<Long>,
    showType: Boolean,
    onDone: (Item) -> Unit
) {
    val sale = input("Sale rate", "", DEC, side = 20)
    val cost = input("Purchase rate", "", DEC, side = 20)
    val type = Segmented(this, listOf("Product", "Service"), 0) { }
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(8), 0, 0)
        val head = label(name, 16f, bold = true)
        head.setPadding(dp(20), 0, dp(20), dp(8))
        addView(head)
        if (showType) addView(type.view)
        addView(sale)
        addView(cost)
    }
    AlertDialog.Builder(this)
        .setTitle("Item not found. Create it?")
        .setView(col)
        .setPositiveButton("Create") { _, _ ->
            val product = !showType || type.selected == 0
            val item = Item(
                name = name,
                type = if (product) ItemType.PRODUCT else ItemType.SERVICE,
                unit = if (product) "pcs" else "job",
                saleRate = sale.text.toString().toNum(),
                purchaseRate = cost.text.toString().toNum()
            )
            val id = ItemRepo.insert(item)
            if (catId != 0L) ItemMeta.save(id, ItemExtra(catId, 0L, valueIds))
            onDone(item.copy(id = id))
        }
        .setNegativeButton("Cancel", null)
        .show()
}