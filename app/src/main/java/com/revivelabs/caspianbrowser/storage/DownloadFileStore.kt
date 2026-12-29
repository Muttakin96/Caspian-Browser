package com.revivelabs.caspianbrowser.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.content.SharedPreferences
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.util.UUID

/** Bridges Cefrium's filesystem destination to Android's Downloads and SAF destinations. */
class DownloadFileStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences = appContext.getSharedPreferences("download_destinations", Context.MODE_PRIVATE)
    private val stagingDirectory = File(
        appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: appContext.filesDir,
        ".caspian-staging"
    ).apply { mkdirs() }

    fun stagingPath(suggestedName: String, isPrivate: Boolean = false): String {
        if (!stagingDirectory.exists() && !stagingDirectory.mkdirs()) {
            throw IOException("Could not create download staging directory")
        }
        val safeName = suggestedName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._ -]"), "_")
            .ifBlank { "download" }
        val prefix = if (isPrivate) "private_" else ""
        return File(stagingDirectory, "$prefix${UUID.randomUUID()}_${safeName}").absolutePath
    }

    fun cleanupPrivateStaging() {
        stagingDirectory.listFiles()
            ?.filter { it.name.startsWith("private_") }
            ?.forEach(File::delete)
    }

    fun cleanupOrphanedPartialFiles(retainedPaths: Set<String>) {
        stagingDirectory.listFiles()
            ?.filter { it.name.endsWith(".part") && it.absolutePath !in retainedPaths }
            ?.forEach(File::delete)
    }

    fun stagedFilesAwaitingPublish(): List<File> =
        stagingDirectory.listFiles()
            ?.filter { it.isFile && !it.name.endsWith(".part") && preferences.contains(it.absolutePath) }
            .orEmpty()

    fun rememberDestination(stagingPath: String, destination: Uri?, fileName: String): Boolean =
        preferences.edit()
            .putString(stagingPath, destination?.toString() ?: "")
            .putString("$stagingPath#name", fileName)
            .commit()

    fun rememberedFileName(stagingPath: String): String? =
        preferences.getString("$stagingPath#name", null)

    fun rememberedDestination(stagingPath: String): Uri? {
        if (!preferences.contains(stagingPath)) return null
        return preferences.getString(stagingPath, "")?.takeIf(String::isNotEmpty)?.let(Uri::parse)
    }

    fun hasRememberedDestination(stagingPath: String): Boolean =
        preferences.contains(stagingPath)

    fun forgetDestination(stagingPath: String) {
        // Keep the display name for the completed download record after staging moves.
        preferences.edit().remove(stagingPath).apply()
    }

    fun forgetDisplayName(stagingPath: String) {
        preferences.edit().remove("$stagingPath#name").apply()
    }

    private fun forgetDownload(stagingPath: String) {
        preferences.edit().remove(stagingPath).remove("$stagingPath#name").apply()
    }

    @Throws(IOException::class)
    fun publishToDownloads(stagingPath: String, fileName: String, mimeType: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, uniqueDisplayName(fileName))
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/Caspian Browser"
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = appContext.contentResolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        ) ?: throw IOException("Could not create Downloads entry")
        try {
            appContext.contentResolver.openOutputStream(uri, "w")?.use { output ->
                FileInputStream(stagingPath).use { input -> input.copyTo(output) }
            } ?: throw IOException("Could not open Downloads destination")
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            if (appContext.contentResolver.update(uri, values, null, null) <= 0) {
                throw IOException("Could not publish Downloads entry")
            }
            File(stagingPath).delete()
            forgetDestination(stagingPath)
            return uri
        } catch (error: Exception) {
            appContext.contentResolver.delete(uri, null, null)
            throw error
        }
    }

    @Throws(IOException::class)
    fun publishToUri(stagingPath: String, destination: Uri) {
        try {
            appContext.contentResolver.openOutputStream(destination, "wt")?.use { output ->
                FileInputStream(stagingPath).use { input -> input.copyTo(output) }
            } ?: throw IOException("Could not open selected destination")
        } catch (error: Exception) {
            // CreateDocument returns a newly created document. Clear any partial
            // bytes when the provider supports truncation; retain staging for retry.
            runCatching {
                appContext.contentResolver.openOutputStream(destination, "wt")?.close()
            }
            throw error
        }
        File(stagingPath).delete()
        releaseWritePermission(destination)
        forgetDestination(stagingPath)
    }

    fun discard(stagingPath: String) {
        rememberedDestination(stagingPath)?.let(::releaseWritePermission)
        File(stagingPath).delete()
        File(stagingPath + ".part").delete()
        forgetDownload(stagingPath)
    }

    fun releaseWritePermission(destination: Uri) {
        runCatching {
            appContext.contentResolver.releasePersistableUriPermission(
                destination,
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
    }

    private fun uniqueDisplayName(fileName: String): String =
        fileName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .ifBlank { "download" }
}
