package com.getapp.ui.utils

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import java.io.File

object EventImageStorage {

    private const val IMAGES_DIR = "event_images"

    /** Copie l'image choisie dans le stockage interne de l'app et retourne le chemin absolu. */
    fun saveFromUri(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, IMAGES_DIR).apply { mkdirs() }
            val outFile = File(dir, "event_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteLocalFileIfExists(imagePath: String) {
        if (imagePath.isBlank() || imagePath.startsWith("http")) return
        val file = File(imagePath)
        if (file.exists()) file.delete()
    }

    fun showPreview(imageView: ImageView, imagePath: String) {
        if (imagePath.isBlank()) {
            imageView.setImageDrawable(null)
            return
        }
        val model: Any = if (imagePath.startsWith("http")) imagePath else File(imagePath)
        Glide.with(imageView)
            .load(model)
            .centerCrop()
            .into(imageView)
    }
}
