package com.example.salespro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var content: FrameLayout
    private lateinit var nav: BottomNav
    private lateinit var topTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        AppTheme.init(this)
        Db.init(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(AppTheme.background)
            fitsSystemWindows = true
        }
        content = FrameLayout(this)
        nav = BottomNav(this) { show(it) }

        root.addView(topBar())
        root.addView(content, LinearLayout.LayoutParams(MATCH, 0, 1f))
        root.addView(nav.view)
        setContentView(root)
        show(0)
    }

    private fun topBar(): View {
        val title = label(companyName(), 18f, Color.WHITE, true)
        title.gravity = Gravity.CENTER_VERTICAL
        title.setPadding(dp(16), dp(14), dp(16), dp(14))
        title.setBackgroundColor(AppTheme.primary)
        topTitle = title
        return title
    }

    private fun show(index: Int) {
        Back.handler = null
        val page: View = when (index) {
            0 -> homeScreen()
            1 -> customersScreen()
            2 -> itemsScreen()
            3 -> documentsScreen()
            else -> reportsScreen()
        }
        content.removeAllViews()
        content.addView(page)
        nav.select(index)
    }

    /** Opens a customer's ledger in place of the current tab. */
    fun openLedger(customer: Party) {
        content.removeAllViews()
        content.addView(ledgerView(customer) { show(1) })
        Back.handler = { show(1); true }
    }

    /** Opens a supplier's ledger in place of the current tab. */
    fun openSupplierLedger(supplier: Party) {
        content.removeAllViews()
        content.addView(supplierLedgerView(supplier) { show(1) })
        Back.handler = { show(1); true }
    }

    /** Opens the service jobs screen (it handles its own Back). */
    fun openJobs() {
        content.removeAllViews()
        content.addView(jobsView { show(0) })
    }

    /** Opens the company info form. */
    fun openCompany() {
        content.removeAllViews()
        content.addView(companyView(
            onBack = { show(0) },
            onSaved = {
                topTitle.text = companyName()
                show(0)
            }
        ))
        Back.handler = { show(0); true }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        when (requestCode) {
            REQ_BACKUP -> {
                toast(if (writeBackup(uri)) "Backup saved" else "Backup failed")
                show(0)
            }
            REQ_RESTORE -> confirmRestore(uri)
            REQ_LOGO -> {
                toast(if (saveLogo(uri)) "Logo saved" else "Could not use this image")
                openCompany()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!Back.handle()) super.onBackPressed()
    }
}