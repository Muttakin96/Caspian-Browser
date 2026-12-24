package com.revivelabs.arcanebrowser.downloads

import android.content.Context
import android.net.Uri
import com.revivelabs.arcanebrowser.engine.BrowserSessionManager
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadObserver
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRecord
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadRequest
import com.revivelabs.arcanebrowser.engine.api.BrowserDownloadSubscription
import com.revivelabs.arcanebrowser.storage.DownloadFileStore
import java.util.concurrent.ExecutorService

/** Process-owned download tracking; it does not retain an Activity. */
class BrowserDownloadCoordinator(
    context: Context,
    private val sessions: BrowserSessionManager,
    private val publisher: ExecutorService
) {
    private val fileStore = DownloadFileStore(context)
    private val records = LinkedHashMap<String, BrowserDownloadRecord>()
    private val normalSubscription: BrowserDownloadSubscription
    private var privateSubscription: BrowserDownloadSubscription? = null

    init {
        normalSubscription = sessions.observeDownloads(
            "default",
            false,
            BrowserDownloadObserver(::onDownloadChanged)
        )
        sessions.getDownloads("default", false) { downloads ->
            downloads.forEach(::onDownloadChanged)
        }
    }

    fun beginDownload(request: BrowserDownloadRequest, destination: Uri?) {
        val stagingPath = fileStore.stagingPath(request.id, request.suggestedName)
        fileStore.rememberDestination(stagingPath, destination, request.suggestedName)
        request.allow(stagingPath)
    }

    fun setPrivateContextActive(active: Boolean) {
        if (active && privateSubscription == null) {
            privateSubscription = sessions.observeDownloads(
                null,
                true,
                BrowserDownloadObserver(::onDownloadChanged)
            )
        } else if (!active) {
            privateSubscription?.close()
            privateSubscription = null
        }
    }

    fun records(): List<BrowserDownloadRecord> =
        records.values.sortedByDescending(BrowserDownloadRecord::startTimeMillis)

    fun displayName(record: BrowserDownloadRecord): String =
        fileStore.rememberedFileName(record.filePath)
            ?: record.filePath.substringAfterLast('/').ifBlank { record.url }

    private fun onDownloadChanged(record: BrowserDownloadRecord) {
        if (!record.isPrivate) records[record.id] = record

        if (record.state == "CANCELED" && record.filePath.isNotBlank()) {
            fileStore.discard(record.filePath)
            return
        }
        if (record.state != "COMPLETE" || record.filePath.isBlank()) return
        if (!fileStore.hasRememberedDestination(record.filePath)) return

        val destination = fileStore.rememberedDestination(record.filePath)
        val fileName = fileStore.rememberedFileName(record.filePath)
            ?: record.filePath.substringAfterLast('/')
        publisher.execute {
            runCatching {
                if (destination == null) {
                    fileStore.publishToDownloads(record.filePath, fileName, record.mimeType)
                } else {
                    fileStore.publishToUri(record.filePath, destination)
                }
            }
        }
    }
}
