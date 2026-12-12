package com.example.data.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ImportedAudioResult(
    val displayName: String,
    val storedPathOrUri: String
)

object AudioFileImportHelper {

    fun queryDisplayName(context: Context, uri: Uri): String {
        var rawName = ""
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        rawName = cursor.getString(idx).orEmpty()
                    }
                }
            }
        } catch (_: Exception) {
        }
        val clean = rawName
            .substringBeforeLast('.')
            .trim()
        return clean.ifBlank { "صوت من الهاتف" }
    }

    fun importAudioToInternalStorage(context: Context, uri: Uri): ImportedAudioResult? {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }

        val displayName = queryDisplayName(context, uri)
        val mime = try {
            context.contentResolver.getType(uri).orEmpty()
        } catch (_: Exception) {
            ""
        }
        val ext = when {
            mime.contains("ogg", ignoreCase = true) -> "ogg"
            mime.contains("mp4", ignoreCase = true) || mime.contains("m4a", ignoreCase = true) -> "m4a"
            mime.contains("wav", ignoreCase = true) -> "wav"
            mime.contains("aac", ignoreCase = true) -> "aac"
            else -> "mp3"
        }

        return try {
            val dir = File(context.filesDir, "custom_audio")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "snd_${UUID.randomUUID().toString().take(10)}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return ImportedAudioResult(displayName, uri.toString())

            if (outFile.exists() && outFile.length() > 0L) {
                ImportedAudioResult(displayName, outFile.absolutePath)
            } else {
                ImportedAudioResult(displayName, uri.toString())
            }
        } catch (_: Exception) {
            ImportedAudioResult(displayName, uri.toString())
        }
    }
}
