package com.revivelabs.arcanebrowser.downloads

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat

object TorrentTransferScheduler {
    private const val JOB_ID = 0x415243

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val scheduler = appContext.getSystemService(JobScheduler::class.java)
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
                ContextCompat.startForegroundService(
                    appContext,
                    Intent(appContext, TorrentTransferService::class.java)
                )
            }
        } else {
            ContextCompat.startForegroundService(
                appContext,
                Intent(appContext, TorrentTransferService::class.java)
            )
        }
    }

    fun cancel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
        }
        context.stopService(Intent(context, TorrentTransferService::class.java))
    }
}
