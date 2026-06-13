package dev.naturalise.quiz.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ImageShare {

    /**
     * Writes the bitmap into the app's cache/share dir, gets a content:// URI
     * via FileProvider, and fires ACTION_SEND with image/png. The chooser is
     * launched with FLAG_ACTIVITY_NEW_TASK so this can be called from a
     * non-activity context (e.g. an applicationContext held by a controller).
     */
    fun share(context: Context, bitmap: Bitmap, filename: String, subject: String? = null) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
