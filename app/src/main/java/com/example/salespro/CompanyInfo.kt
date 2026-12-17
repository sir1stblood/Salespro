package com.example.salespro

import android.content.Context

private const val PREFS = "salespro_company"

private fun Context.cp() = getSharedPreferences(PREFS, Context.MODE_PRIVATE)

fun Context.companyName(): String =
    cp().getString("name", "")?.takeIf { it.isNotBlank() } ?: AppConfig.COMPANY_NAME

fun Context.companyPhone(): String = cp().getString("phone", "") ?: ""

fun Context.companyAddress(): String = cp().getString("address", "") ?: ""

fun Context.saveCompany(name: String, phone: String, address: String) {
    cp().edit()
        .putString("name", name)
        .putString("phone", phone)
        .putString("address", address)
        .apply()
}

/** Phone and address, skipping blank ones. */
fun Context.companyLines(): List<String> =
    listOf(companyPhone(), companyAddress()).filter { it.isNotBlank() }