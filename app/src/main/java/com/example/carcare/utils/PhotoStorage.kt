package com.example.carcare.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

private const val MAX_PHOTO_SIZE = 1000

// copies the photo to the app folder (smaller) and returns the path
fun saveVehiclePhoto(context: Context, uri: Uri): String? {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return null
    val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null

    val longerSide = maxOf(original.width, original.height)
    val bitmap = if (longerSide > MAX_PHOTO_SIZE) {
        val scale = MAX_PHOTO_SIZE.toFloat() / longerSide
        val width = (original.width * scale).toInt()
        val height = (original.height * scale).toInt()
        Bitmap.createScaledBitmap(original, width, height, true)
    } else {
        original
    }

    val file = File(context.filesDir, "vehicle_${System.currentTimeMillis()}.jpg")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
    return file.absolutePath
}
