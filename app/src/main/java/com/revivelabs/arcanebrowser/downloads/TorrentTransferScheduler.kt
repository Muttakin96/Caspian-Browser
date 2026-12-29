package com.revivelabs.caspianbrowser.downloads

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat

object TorrentTransferScheduler {
    private const val JOB_ID = 0x415243

    @Volatile private var scheduledOrRunning = false

    @Synchronized
    fun schedule(context: Context) {
        if (scheduledOrRunning) return
        val appContext = context.applicationContext
        scheduledOrRunning = true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val scheduler = appContext.getSystemService(JobScheduler::class.java)
            if (scheduler?.getPendingJob(JOB_ID) != null) return
            val result = runCatching {
                val job = JobInfo.Builder(
                    JOB_ID,
                    ComponentName(appContext, TorrentTransferJobService::class.java)
                )
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setUserInitiated(true)
                    .build()
                scheduler?.schedule(job) ?: JobScheduler.RESULT_FAILURE
            }.getOrDefault(JobScheduler.RESULT_FAILURE)
            if (result != JobScheduler.RESULT_SUCCESS) {
                startFallbackService(appContext)
            }
        } else {
            startFallbackService(appContext)
        }
    }

    @Synchronized
    fun cancel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
        }
        context.stopService(Intent(context, TorrentTransferService::class.java))
        markStopped()
    }

    fun markStarted() {
        scheduledOrRunning = true
    }

    @Synchronized
    fun markStopped() {
        scheduledOrRunning = false
    }

    private fun startFallbackService(context: Context) {
        runCatching {
            ContextCompat.startForegroundService(
                context,
                Intent(context, TorrentTransferService::class.java)
            )
        }.onFailure {
            scheduledOrRunning = false
        }
    }
}
