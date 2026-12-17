package com.example.salespro

/** Lets a screen handle the phone's Back button (e.g. close an open form). */
object Back {
    var handler: (() -> Boolean)? = null

    fun handle(): Boolean = handler?.invoke() ?: false
}