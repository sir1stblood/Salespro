package com.example.salespro

import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

private const val MULTI =
    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE

/** The document form. Extra buttons and actions: DocFormActions.kt. */
class DocumentForm(
    internal val ctx: Context,
    internal val type: String,
    internal val existing: Document?,
    internal val onClose: () -> Unit
) {
    internal val isPurchase = type == DocType.PURCHASE
    internal val isSale = type == DocType.INVOICE
    private val partyRepo = if (isPurchase) Suppliers else Customers
    private val noun = if (isPurchase) "supplier" else "customer"
    internal val draft = DocDraft().also { d -> existing?.let { d.load(it) } }
    private var party: Party? = existing?.let { partyRepo.get(it.partyId) }
    private val partyField =
        ctx.pickerField(party?.name ?: "Tap to select $noun") { chooseParty() }
    private val linesBox = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
    internal val totals = TotalsPanel(ctx, draft, isSale)
    private val bg = AppTheme.surface
    private val validIn = ctx.input("Days", validDays(existing), InputType.TYPE_CLASS_NUMBER, bg)
    private val supplierIn = ctx.input("Invoice no.", existing?.supplierInvNo ?: "", bg = bg)
    private val notesIn = ctx.input("Notes / Terms", existing?.notes ?: "", MULTI, bg)
    internal val holder = FrameLayout(ctx)
    val view: View = holder
    internal val form: View = build()

    init { holder.addView(form) }

    private fun build(): View {
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, ctx.dp(32))
            val title = if (existing == null) "New ${docTitle(type)}" else docTitle(type)
            addView(ctx.formHeader(title) { onClose() })
            val number = existing?.number ?: DocumentRepo.nextNumber(type)
            val date = dateText(existing?.date ?: System.currentTimeMillis())
            val link = if (isPurchase) existing?.let { linkedInvoice(it.id) } else null
            val tail = (if (link != null) "  •  for ${link.number}" else "") +
                (if (isPurchase && existing?.status == Status.COMPLETED) "  •  Completed" else "")
            val info = ctx.label("$number  •  $date$tail", 13f, AppTheme.textSub)
            info.setPadding(ctx.dp(16), 0, ctx.dp(16), ctx.dp(4))
            addView(info)
            addView(ctx.captioned(noun.replaceFirstChar { it.uppercase() }, partyField))
            if (type == DocType.QUOTATION) addView(ctx.captioned("Valid for (days)", validIn))
            if (isPurchase) addView(ctx.captioned("Supplier invoice no.", supplierIn))
            val items = ctx.label("Items", 16f, bold = true)
            items.setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), 0)
            addView(items)
            addView(linesBox)
            addView(ctx.button("+ Add Item", AppTheme.success) { openAddLine() })
            addView(totals.view)
            addView(ctx.captioned("Notes", notesIn))
            addView(ctx.button("Save ${docTitle(type)}") { save() })
            addExtraButtons(this)
            existing?.let { e ->
                addView(ctx.button("Delete", AppTheme.danger) {
                    ctx.confirmDeleteDocument(e, onClose)
                })
            }
        }
        renderLines()
        totals.refresh()
        return ScrollView(ctx).apply { addView(col) }
    }

    internal fun renderLines() {
        linesBox.removeAllViews()
        if (draft.lines.isEmpty()) linesBox.addView(ctx.placeholderCard("No items added yet."))
        draft.lines.forEach { line ->
            linesBox.addView(ctx.lineRow(line, isSale,
                onChange = { totals.refresh() },
                onRemove = {
                    draft.lines.remove(line)
                    renderLines()
                    totals.refresh()
                }))
        }
    }

    private fun chooseParty() {
        ctx.pickFrom("Select $noun", partyRepo.all(), { it.name },
            "Add a $noun first (Customers tab).") { p ->
            party = p
            partyField.text = p.name
        }
    }

    internal fun saveNow(quiet: Boolean): Long = ctx.trySaveDoc(
        type, existing, party, draft, validIn.text.toString().toNum().toInt(),
        supplierIn.text.toString().trim(), notesIn.text.toString().trim(), quiet
    )

    private fun save() {
        if (saveNow(false) != 0L) onClose()
    }
}