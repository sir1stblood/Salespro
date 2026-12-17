package com.example.salespro

import java.util.Locale

fun money(v: Double): String = String.format(Locale.US, "%,.2f", v)

fun qty(v: Double): String =
    if (v == Math.floor(v)) v.toLong().toString()
    else String.format(Locale.US, "%.2f", v)

/** Text for an input field: blank when null or zero. */
fun numText(v: Double?): String =
    if (v == null || v == 0.0) "" else qty(v)

fun String.toNum(): Double = trim().toDoubleOrNull() ?: 0.0