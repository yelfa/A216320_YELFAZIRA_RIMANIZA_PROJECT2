package com.example.a216320_yelfazira_rimaniza_project2.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

data class CameraImageRequest(val uri: Uri, val filePath: String)

fun createCameraImageRequest(context: Context): CameraImageRequest? = runCatching {
    val folder = File(context.filesDir, "food_images").apply { mkdirs() }
    val file = File(folder, "food_${System.currentTimeMillis()}.jpg")
    val authority = "${context.packageName}.fileprovider"
    CameraImageRequest(FileProvider.getUriForFile(context, authority, file), file.absolutePath)
}.getOrNull()

fun copyUriToAppStorage(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { source ->
        val folder = File(context.filesDir, "food_images").apply { mkdirs() }
        val extension = when (context.contentResolver.getType(uri)?.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> "jpg"
        }
        val file = File(folder, "food_${System.currentTimeMillis()}.$extension")
        FileOutputStream(file).use { output -> source.copyTo(output) }
        file.absolutePath
    }
}.getOrNull()

fun decodeFoodBitmap(filePath: String, maxDimension: Int = 1400): Bitmap? {
    if (filePath.isBlank()) return null
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(filePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            null
        } else {
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(filePath, options)
        }
    }.getOrNull()
}
