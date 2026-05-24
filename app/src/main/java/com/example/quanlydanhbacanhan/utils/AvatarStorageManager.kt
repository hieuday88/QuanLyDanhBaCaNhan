package com.example.quanlydanhbacanhan.utils

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object AvatarStorageManager {
    private const val AVATAR_DIRECTORY = "contact_avatars"
    private const val AUTHORITY_SUFFIX = ".fileprovider"

    fun createCameraOutputUri(context: Context): Uri {
        val file = createAvatarFile(context)
        return FileProvider.getUriForFile(
            context,
            context.packageName + AUTHORITY_SUFFIX,
            file
        )
    }

    fun persistGalleryUri(context: Context, uri: Uri): String {
        val takeFlags =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
        }

        return uri.toString()
    }

    fun cleanupOrphanedCameraImage(context: Context, uriString: String?) {
        val uri = uriString?.toUriOrNull() ?: return
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) return
        if (uri.authority != context.packageName + AUTHORITY_SUFFIX) return

        runCatching {
            File(uri.path.orEmpty()).takeIf { it.exists() }?.delete()
        }
    }

    private fun createAvatarFile(context: Context): File {
        val directory = File(context.filesDir, AVATAR_DIRECTORY).apply { mkdirs() }
        return File(directory, "avatar_${System.currentTimeMillis()}.jpg")
    }

    private fun String.toUriOrNull(): Uri? = runCatching { Uri.parse(this) }.getOrNull()
}
