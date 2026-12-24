package com.revivelabs.arcanebrowser.downloads

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * Publishes a completed torrent directory while preserving its relative file structure.
 * Call from the download executor; this class performs blocking storage operations.
 */
class TorrentFilePublisher(context: Context) {
    private val appContext = context.applicationContext

    @Throws(IOException::class)
    fun publish(
        sourceDirectory: File,
        torrentName: String,
        destinationTree: Uri? = null
    ) {
        if (!sourceDirectory.isDirectory) {
            throw IOException("Torrent staging directory is unavailable")
        }
        val rootName = safeSegment(torrentName).ifBlank { "Torrent" }
        if (destinationTree == null) {
            publishToDownloads(sourceDirectory, rootName)
        } else {
            publishToTree(sourceDirectory, rootName, destinationTree)
        }
    }

    private fun publishToDownloads(source: File, torrentName: String) {
        val created = mutableListOf<Uri>()
        try {
            copyFiles(source, source) { file, relativePath ->
                val displayName = safeSegment(file.name).ifBlank { "download" }
                val relativeDirectory = relativePath.substringBeforeLast('/', "")
                    .split('/')
                    .filter(String::isNotBlank)
                    .joinToString("/") { safeSegment(it) }
                val folder = buildString {
                    append("Download/Arcane Browser/")
                    append(torrentName)
                    if (relativeDirectory.isNotEmpty()) {
                        append("/")
                        append(relativeDirectory)
                    }
                    append("/")
                }
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType(file.name))
                    put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = appContext.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
                ) ?: throw IOException("Could not create Downloads entry for $displayName")
                created += uri
                appContext.contentResolver.openOutputStream(uri, "w")?.use { output ->
                    FileInputStream(file).use { input -> input.copyTo(output) }
                } ?: throw IOException("Could not open Downloads entry for $displayName")
                val published = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }
                if (appContext.contentResolver.update(uri, published, null, null) <= 0) {
                    throw IOException("Could not publish $displayName")
                }
            }
        } catch (error: Exception) {
            created.forEach { uri -> runCatching { appContext.contentResolver.delete(uri, null, null) } }
            throw if (error is IOException) error else IOException("Could not publish torrent", error)
        }
    }

    private fun publishToTree(source: File, torrentName: String, treeUri: Uri) {
        val created = mutableListOf<Uri>()
        try {
            val rootDocumentId = DocumentsContract.getTreeDocumentId(treeUri)
            val rootDocument = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocumentId)
            val torrentFolder = createDirectory(rootDocument, torrentName).also(created::add)
            val directoryCache = mutableMapOf("" to torrentFolder)
            copyFiles(source, source) { file, relativePath ->
                val parentPath = relativePath.substringBeforeLast('/', "")
                val parent = directoryCache[parentPath] ?: run {
                    var current = torrentFolder
                    var accumulated = ""
                    parentPath.split('/').filter(String::isNotBlank).forEach { segment ->
                        accumulated = if (accumulated.isEmpty()) segment else "$accumulated/$segment"
                        current = directoryCache[accumulated] ?: createDirectory(
                            current, safeSegment(segment)
                        ).also {
                            created += it
                            directoryCache[accumulated] = it
                        }
                    }
                    current
                }
                val document = DocumentsContract.createDocument(
                    appContext.contentResolver,
                    parent,
                    mimeType(file.name),
                    safeSegment(file.name).ifBlank { "download" }
                ) ?: throw IOException("Could not create ${file.name}")
                created += document
                appContext.contentResolver.openOutputStream(document, "w")?.use { output ->
                    FileInputStream(file).use { input -> input.copyTo(output) }
                } ?: throw IOException("Could not open ${file.name}")
            }
        } catch (error: Exception) {
            created.asReversed().forEach { uri ->
                runCatching { DocumentsContract.deleteDocument(appContext.contentResolver, uri) }
            }
            throw if (error is IOException) error else IOException("Could not publish torrent", error)
        }
    }

    private fun createDirectory(parent: Uri, name: String): Uri =
        DocumentsContract.createDocument(
            appContext.contentResolver,
            parent,
            DocumentsContract.Document.MIME_TYPE_DIR,
            safeSegment(name).ifBlank { "Torrent" }
        ) ?: throw IOException("Could not create destination folder")

    private fun copyFiles(
        root: File,
        current: File,
        publishFile: (File, String) -> Unit
    ) {
        val children = current.listFiles()?.sortedBy(File::getName)
            ?: throw IOException("Could not read torrent staging directory")
        children.forEach { child ->
            if (child.isDirectory) {
                copyFiles(root, child, publishFile)
            } else if (child.isFile) {
                val relative = child.relativeTo(root).invariantSeparatorsPath
                publishFile(child, relative)
            }
        }
    }

    private fun safeSegment(value: String): String =
        value.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .trim()
            .take(120)

    private fun mimeType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "application/octet-stream"
    }
}
