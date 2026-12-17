package com.example.salespro

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient

/** Kept so the WebView is not garbage-collected before printing starts. */
private var printView: WebView? = null

/** Plain text version of a document, for WhatsApp / SMS / email. */
fun Context.docText(d: Document): String {
    val sb = StringBuilder()
    sb.append(companyName()).append("\n")
    companyLines().forEach { sb.append(it).append("\n") }
    sb.append("\n").append(docTitle(d.type)).append(" ").append(d.number).append("\n")
    sb.append("Date: ").append(dateText(d.date)).append("\n")
    sb.append("Customer: ").append(d.partyName).append("\n\n")
    LineRepo.forDoc(d.id).forEachIndexed { i, l ->
        sb.append("${i + 1}. ${l.description}\n")
        sb.append("   ${qty(l.qty)} x ${money(l.rate)} = ${money(l.amount)}\n")
    }
    sb.append("\nSubtotal: ").append(money(d.subtotal)).append("\n")
    if (d.discount > 0.004) sb.append("Discount: -${money(d.discount)}\n")
    val tax = d.total - d.subtotal + d.discount
    if (tax > 0.004) sb.append("Tax: ${money(tax)}\n")
    sb.append("Total: ").append(money(d.total)).append("\n")
    if (d.type == DocType.INVOICE) {
        sb.append("Paid: ").append(money(d.paid)).append("\n")
        sb.append("Due: ").append(money(d.due())).append("\n")
    }
    if (d.notes.isNotEmpty()) sb.append("\n").append(d.notes).append("\n")
    return sb.toString()
}

fun Context.shareDoc(doc: Document) {
    val d = DocumentRepo.get(doc.id) ?: doc
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${docTitle(d.type)} ${d.number}")
        putExtra(Intent.EXTRA_TEXT, docText(d))
    }
    val chooser = Intent.createChooser(send, "Share")
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(chooser)
}

/** Opens the Android print dialog; choose "Save as PDF" there for a PDF. */
fun Context.printDoc(doc: Document) {
    val d = DocumentRepo.get(doc.id) ?: doc
    val host = this
    val html = docHtml(d)
    val web = WebView(host)
    var started = false
    web.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            if (started) return
            started = true
            val name = "${docTitle(d.type)}_${d.number}"
            val pm = host.getSystemService(Context.PRINT_SERVICE) as PrintManager
            pm.print(name, view.createPrintDocumentAdapter(name),
                PrintAttributes.Builder().build())
        }
    }
    printView = web
    web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
}