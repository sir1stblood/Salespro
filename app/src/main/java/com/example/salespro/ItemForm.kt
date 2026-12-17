package com.example.salespro

import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.ScrollView
import android.widget.TextView

private const val NAME_TYPE =
    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
private const val DECIMAL_TYPE =
    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

fun Context.showItemForm(
    title: String,
    existing: Item?,
    onSave: (Item, ItemExtra) -> Unit,
    onDelete: () -> Unit
) {
    val extra = if (existing != null) ItemMeta.get(existing.id) else ItemExtra()
    val name = input("Name", existing?.name ?: "", NAME_TYPE)
    val unit = input("Unit (pcs, kg, m ...)", existing?.unit ?: "pcs")
    val stock = input("Stock quantity", numText(existing?.stock), DECIMAL_TYPE)
    val sale = input("Sale rate", numText(existing?.saleRate), DECIMAL_TYPE)
    val cost = input("Purchase rate (optional)", numText(existing?.purchaseRate), DECIMAL_TYPE)

    // Auto name: follows the chips until the user types their own name.
    var lastAuto = ""
    val picker = ItemOptionsPicker(this, extra.categoryId, extra.valueIds) { auto ->
        val cur = name.text.toString().trim()
        if (cur.isEmpty() || cur == lastAuto) name.setText(auto)
        lastAuto = auto
    }
    lastAuto = picker.autoName()

    var supplierId = extra.supplierId
    lateinit var supplierField: TextView
    supplierField = pickerField(supplierLabel(supplierId)) {
        chooseSupplier { id ->
            supplierId = id
            supplierField.text = supplierLabel(id)
        }
    }

    val productOnly = listOf(unit, stock)
    fun applyType(index: Int) {
        productOnly.forEach {
            it.visibility = if (index == 0) View.VISIBLE else View.GONE
        }
    }
    val start = if (existing?.type == ItemType.SERVICE) 1 else 0
    val type = Segmented(this, listOf("Product", "Service"), start) { applyType(it) }
    applyType(type.selected)

    val optionsBox = captioned("Category & options", picker.view)
    val supplierBox = captioned("Default supplier", supplierField)
    val content = ScrollView(this).apply {
        addView(formColumn(
            type.view, optionsBox, name, supplierBox, unit, stock, sale, cost
        ))
    }

    showFormDialog(
        title = title,
        content = content,
        deletable = existing != null,
        deleteMessage = "Delete ${existing?.name}?",
        onSave = {
            val n = name.text.toString().trim()
            if (n.isEmpty()) {
                name.error = "Name is required"
                false
            } else {
                val product = type.selected == 0
                val item = Item(
                    id = existing?.id ?: 0L,
                    name = n,
                    type = if (product) ItemType.PRODUCT else ItemType.SERVICE,
                    unit = if (product) unit.text.toString().trim().ifEmpty { "pcs" } else "job",
                    stock = if (product) stock.text.toString().toNum() else 0.0,
                    saleRate = sale.text.toString().toNum(),
                    purchaseRate = cost.text.toString().toNum()
                )
                onSave(item, ItemExtra(picker.categoryId, supplierId, picker.valueIds()))
                true
            }
        },
        onDelete = onDelete
    )
}