package com.example.salespro

import android.content.Context

private const val CSS =
    "body{font-family:sans-serif;font-size:14px;color:#222;padding:12px}" +
    "h1{font-size:22px;margin:0}h2{font-size:16px;margin:4px 0 12px}" +
    "table{width:100%;border-collapse:collapse;margin-top:12px}" +
    "th,td{border-bottom:1px solid #ccc;padding:6px;text-align:left}" +
    ".r{text-align:right}.t td{border:none;padding:3px 6px}" +
    ".big td{font-weight:bold;font-size:16px}"

private fun esc(s: String): String =
    s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

private fun StringBuilder.sum(name: String, value: String, cls: String = "") {
    append("<tr class='").append(cls).append("'><td>").append(name)
    append("</td><td class='r'>").append(value).append("</td></tr>")
}

/** Printable HTML page of a quotation or invoice. */
fun Context.docHtml(d: Document): String {
    val c = Customers.get(d.partyId)
    val sb = StringBuilder()
    sb.append("<html><head><meta charset='utf-8'><style>").append(CSS)
    sb.append("</style></head><body>")
    val logo = logoDataUri()
    if (logo != null) {
        sb.append("<img src='").append(logo)
        sb.append("' style='max-height:80px;max-width:240px;display:block;margin-bottom:6px'>")
    }
    sb.append("<h1>").append(esc(companyName())).append("</h1>")
    val info = companyLines()
    if (info.isNotEmpty()) {
        sb.append("<div>").append(info.joinToString("<br>") { esc(it) })
        sb.append("</div>")
    }
    sb.append("<h2>").append(esc(docTitle(d.type))).append(" ")
    sb.append(esc(d.number)).append("</h2>")
    sb.append("<div>Date: ").append(dateText(d.date)).append("</div>")
    if (d.type == DocType.QUOTATION && d.validUntil != 0L) {
        sb.append("<div>Valid until: ").append(dateText(d.validUntil)).append("</div>")
    }
    sb.append("<p><b>").append(esc(d.partyName)).append("</b>")
    if (c != null && c.phone.isNotEmpty()) sb.append("<br>").append(esc(c.phone))
    if (c != null && c.address.isNotEmpty()) sb.append("<br>").append(esc(c.address))
    sb.append("</p><table><tr><th>#</th><th>Description</th>")
    sb.append("<th class='r'>Qty</th><th class='r'>Rate</th>")
    sb.append("<th class='r'>Amount</th></tr>")
    LineRepo.forDoc(d.id).forEachIndexed { i, l ->
        sb.append("<tr><td>${i + 1}</td><td>${esc(l.description)}</td>")
        sb.append("<td class='r'>${qty(l.qty)}</td>")
        sb.append("<td class='r'>${money(l.rate)}</td>")
        sb.append("<td class='r'>${money(l.amount)}</td></tr>")
    }
    sb.append("</table><table class='t' style='width:60%;margin-left:40%'>")
    sb.sum("Subtotal", money(d.subtotal))
    if (d.discount > 0.004) sb.sum("Discount", "-" + money(d.discount))
    val tax = d.total - d.subtotal + d.discount
    if (tax > 0.004) sb.sum("Tax", money(tax))
    sb.sum("Total", money(d.total), "big")
    if (d.type == DocType.INVOICE) {
        sb.sum("Paid", money(d.paid))
        sb.sum("Due", money(d.due()), "big")
    }
    sb.append("</table>")
    if (d.notes.isNotEmpty()) {
        sb.append("<p>").append(esc(d.notes).replace("\n", "<br>")).append("</p>")
    }
    sb.append("</body></html>")
    return sb.toString()
}