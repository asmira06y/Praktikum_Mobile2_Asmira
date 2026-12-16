package com.example.onlineservice.helpers

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.Serializable

object MediaHelper {
    /**
     * Returns the runtime storage/media permission required by the current Android API level.
     */
    fun requiredImagePermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    /**
     * Converts a picked image [Uri] into a [MultipartBody.Part] for Retrofit upload.
     * Falls back to copying content streams into cache when [Uri.getPath] is not a direct file.
     */
    fun uriToMultipartBodyPart(
        context: Context,
        uri: Uri,
        partName: String = "file"
    ): MultipartBody.Part? {
        val directFile = uri.path?.let { File(it) }?.takeIf { it.exists() }
        val file = directFile ?: copyUriToCacheFile(context, uri) ?: return null
        val requestBody = file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestBody)
    }

    private fun copyUriToCacheFile(context: Context, uri: Uri): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "upload_${System.currentTimeMillis()}.jpg"
        val outFile = File(context.cacheDir, fileName)
        inputStream.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        return outFile
    }
}

inline fun <reified T : Serializable> Intent.getSerializableCompat(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getSerializableExtra(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getSerializableExtra(key) as? T
    }
}
