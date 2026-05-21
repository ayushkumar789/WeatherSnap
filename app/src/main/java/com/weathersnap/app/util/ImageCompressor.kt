package com.weathersnap.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class CompressResult(
    val uri: Uri,
    val originalSize: Long,
    val compressedSize: Long
)

@Singleton
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun compressImage(
        sourceUri: Uri,
        quality: Int = 75
    ): CompressResult = withContext(Dispatchers.IO) {
        val originalSize = resolveFileSize(sourceUri)

        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, sourceUri)
        }

        val compressedFile = File(
            context.filesDir,
            "compressed_images/img_${System.currentTimeMillis()}.jpg"
        ).apply { parentFile?.mkdirs() }

        FileOutputStream(compressedFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        bitmap.recycle()

        CompressResult(
            uri = Uri.fromFile(compressedFile),
            originalSize = originalSize,
            compressedSize = compressedFile.length()
        )
    }

    private fun resolveFileSize(uri: Uri): Long {
        val path = uri.path ?: return 0L
        val file = File(path)
        return if (file.exists()) file.length() else 0L
    }
}
