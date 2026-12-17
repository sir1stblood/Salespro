package com.example.salespro

import android.content.Context
import android.graphics.BitmapFactory
import android.text.InputType
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

private fun Context.logoPreview(): View = ImageView(this).apply {
    setImageBitmap(BitmapFactory.decodeFile(logoFile().path))
    setBackgroundColor(0xFFFFFFFF.toInt())
    adjustViewBounds = true
    scaleType = ImageView.ScaleType.FIT_START
    layoutParams = LinearLayout.LayoutParams(dp(200), WRAP).apply {
        setMargins(dp(16), dp(4), dp(16), dp(4))
    }
}

fun Context.companyView(onBack: () -> Unit, onSaved: () -> Unit): View {
    val bg = AppTheme.surface
    val multi = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
    val nameIn = input("Company name", companyName(), bg = bg)
    val phoneIn = input("Phone", companyPhone(), InputType.TYPE_CLASS_PHONE, bg)
    val addrIn = input("Address", companyAddress(), multi, bg)

    fun persist(): Boolean {
        val name = nameIn.text.toString().trim()
        if (name.isEmpty()) {
            toast("Enter the company name.")
            return false
        }
        saveCompany(
            name,
            phoneIn.text.toString().trim(),
            addrIn.text.toString().trim()
        )
        return true
    }

    val host = this
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, 0, 0, dp(32))
        addView(formHeader("Company Info") { onBack() })
        addView(captioned("Company name", nameIn))
        addView(captioned("Phone", phoneIn))
        addView(captioned("Address", addrIn))
        val cap = label("Logo (printed on invoices)", 14f, AppTheme.textSub)
        cap.setPadding(dp(16), dp(12), dp(16), dp(4))
        addView(cap)
        if (hasLogo()) addView(logoPreview())
        addView(button(if (hasLogo()) "Change Logo" else "Choose Logo") {
            if (persist()) (host as? MainActivity)?.pickLogo()
        })
        if (hasLogo()) {
            addView(button("Remove Logo", AppTheme.danger) {
                removeLogo()
                (host as? MainActivity)?.openCompany()
            })
        }
        addView(button("Save") {
            if (persist()) {
                toast("Saved")
                onSaved()
            }
        })
    }
    return ScrollView(this).apply { addView(col) }
}