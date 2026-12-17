package com.example.salespro

import android.app.AlertDialog
import android.content.Context

private const val DUP = "This name already exists."

/** Long-press menu of a chip: Rename / Delete. */
private fun Context.chipMenu(
    name: String,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    val host = this
    AlertDialog.Builder(host)
        .setTitle(name)
        .setItems(arrayOf("Rename", "Delete")) { _, which ->
            if (which == 0) {
                host.promptText("Rename", name) { onRename(it) }
            } else {
                onDelete()
            }
        }
        .show()
}

fun Context.askDeleteOption(name: String, count: Int, onYes: () -> Unit) {
    val msg = if (count > 0) {
        "\"$name\" is used by $count item(s). Delete anyway? " +
            "The items, stock and invoices will not be deleted."
    } else {
        "Delete \"$name\"?"
    }
    confirm("Delete", msg, onYes)
}

fun Context.newCategory(onDone: (Long) -> Unit) {
    promptText("New category (e.g. Camera, DVR)") { n ->
        val id = CategoryRepo.add(n)
        if (id == 0L) toast(DUP) else onDone(id)
    }
}

fun Context.newGroup(catId: Long, onDone: (Long) -> Unit) {
    promptText("New option group (e.g. Brand, Resolution)") { n ->
        val id = GroupRepo.add(catId, n)
        if (id == 0L) toast(DUP) else onDone(id)
    }
}

fun Context.newValue(group: OptionGroup, onDone: (Long) -> Unit) {
    promptText("New ${group.name} (e.g. Hikvision, 2MP)") { n ->
        val id = ValueRepo.add(group.id, n)
        if (id == 0L) toast(DUP) else onDone(id)
    }
}

/** onDone(removed): false after a rename, true after a delete. */
fun Context.categoryMenu(c: ProductCategory, onDone: (Boolean) -> Unit) {
    chipMenu(c.name, { n ->
        val ok = renameKeepingNames(itemIdsOfCategory(c.id)) {
            CategoryRepo.rename(c.id, n)
        }
        if (ok) onDone(false) else toast(DUP)
    }) {
        askDeleteOption(c.name, CategoryRepo.itemCount(c.id)) {
            CategoryRepo.delete(c.id)
            onDone(true)
        }
    }
}

fun Context.groupMenu(g: OptionGroup, onDone: (Boolean) -> Unit) {
    chipMenu(g.name, { n ->
        if (GroupRepo.rename(g.id, n)) onDone(false) else toast(DUP)
    }) {
        askDeleteOption(g.name, GroupRepo.itemCount(g.id)) {
            GroupRepo.delete(g.id)
            onDone(true)
        }
    }
}

fun Context.valueMenu(v: OptionValue, onDone: (Boolean) -> Unit) {
    chipMenu(v.value, { n ->
        val ok = renameKeepingNames(itemIdsOfValue(v.id)) {
            ValueRepo.rename(v.id, n)
        }
        if (ok) onDone(false) else toast(DUP)
    }) {
        askDeleteOption(v.value, ValueRepo.itemCount(v.id)) {
            ValueRepo.delete(v.id)
            onDone(true)
        }
    }
}