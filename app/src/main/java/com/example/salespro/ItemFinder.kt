package com.example.salespro

/** Items whose name contains every typed word, in any order. */
fun searchItems(text: String): List<Item> {
    val words = text.lowercase().split(" ", "-").filter { it.isNotBlank() }
    if (words.isEmpty()) return emptyList()
    return ItemRepo.all().filter { i ->
        val n = i.name.lowercase()
        words.all { n.contains(it) }
    }
}

/** True when the category has groups and every group has a chosen value. */
fun comboComplete(catId: Long, valueIds: List<Long>): Boolean {
    if (catId == 0L) return false
    val groups = GroupRepo.forCategory(catId)
    return groups.isNotEmpty() && groups.all { g ->
        ValueRepo.forGroup(g.id).any { it.id in valueIds }
    }
}

/** The item of this category that has exactly these option values. */
fun findCombo(catId: Long, valueIds: List<Long>): Item? {
    val ids = Db.db.rawQuery(
        "SELECT id FROM items WHERE category_id = ?",
        arrayOf(catId.toString())
    ).mapAll { it.longOf("id") }
    val want = valueIds.toSet()
    val id = ids.firstOrNull { ItemMeta.get(it).valueIds.toSet() == want }
        ?: return null
    return ItemRepo.get(id)
}