package com.example.salespro

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.File

private const val MAX_SIDE = 400

fun Context.logoFile() = File(filesDir, "company_logo.png")

fun Context.hasLogo(): Boolean = logoFile().exists()

fun Context.removeLogo() {
    logoFile().delete()
}

/** Reads the picked image, shrinks it, keeps a PNG copy inside the app. */
fun Context.saveLogo(uri: Uri): Boolean = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE * 2) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val raw = contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)
    } ?: throw IllegalStateException("Cannot read image")
    val scale = MAX_SIDE.toFloat() / maxOf(raw.width, raw.height)
    val bmp = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            raw,
            (raw.width * scale).toInt().coerceAtLeast(1),
            (raw.height * scale).toInt().coerceAtLeast(1),
            true
        )
    } else raw
    logoFile().outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    true
} catch (e: Exception) {
    false
}

/** The logo as an inline image address for the invoice page, or null. */
fun Context.logoDataUri(): String? {
    val f = logoFile()
    if (!f.exists()) return null
    return try {
        "data:image/png;base64," + Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}