package com.grievease.app.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import android.provider.OpenableColumns

/**
 * STEP 7 — FileUploadHelper
 * Converts an Android content Uri → okhttp3 MultipartBody.Part for multipart upload.
 * Example usage in RaiseComplaintActivity:
 *   val part = FileUploadHelper.uriToMultipart(context, uri, "files")
 *   viewModel.uploadAttachments(complaintId, listOf(part))
 */
object FileUploadHelper {

    fun uriToMultipart(context: Context, uri: Uri, fieldName: String): MultipartBody.Part? {
        return try {
            val fileName = getFileName(context, uri) ?: "upload_${System.currentTimeMillis()}"
            val mimeType  = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val tempFile  = createTempFile(context, uri, fileName)

            val requestBody = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData(fieldName, fileName, requestBody)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** For uploading a single profile photo */
    fun uriToProfilePhotoMultipart(context: Context, uri: Uri): MultipartBody.Part? =
        uriToMultipart(context, uri, "photo")

    private fun getFileName(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) result = cursor.getString(idx)
                }
            }
        }
        if (result == null) {
            result = uri.path?.substringAfterLast('/')
        }
        return result
    }

    private fun createTempFile(context: Context, uri: Uri, fileName: String): File {
        val tempFile = File(context.cacheDir, "upload_$fileName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        return tempFile
    }

    /** Determines if a file is an image based on MIME */
    fun isImage(context: Context, uri: Uri): Boolean =
        context.contentResolver.getType(uri)?.startsWith("image/") == true

    /** Size in MB */
    fun getFileSizeMB(context: Context, uri: Uri): Float {
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0) size = cursor.getLong(idx)
            }
        }
        return size / (1024f * 1024f)
    }
}
