package com.example.salespro

private fun autoNameOf(itemId: Long): String {
    val e = ItemMeta.get(itemId)
    return comboName(e.categoryId, e.valueIds)
}

fun itemIdsOfCategory(catId: Long): List<Long> = Db.db.rawQuery(
    "SELECT id FROM items WHERE category_id = ?", arrayOf(catId.toString())
).mapAll { it.longOf("id") }

fun itemIdsOfValue(valueId: Long): List<Long> = Db.db.rawQuery(
    "SELECT item_id FROM item_options WHERE value_id = ?",
    arrayOf(valueId.toString())
).mapAll { it.longOf("item_id") }

/**
 * Runs rename(). If it worked, items whose name was still the automatic
 * name get the new automatic name. Custom names and old invoice lines stay.
 */
fun renameKeepingNames(itemIds: List<Long>, rename: () -> Boolean): Boolean {
    val before = itemIds.associateWith { autoNameOf(it) }
    if (!rename()) return false
    inTx {
        for ((id, old) in before) {
            val item = ItemRepo.get(id) ?: continue
            val fresh = autoNameOf(id)
            if (old.isNotEmpty() && item.name == old && fresh != old) {
                ItemRepo.update(item.copy(name = fresh))
            }
        }
    }
    return true
}