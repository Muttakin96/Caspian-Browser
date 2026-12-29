package com.revivelabs.caspianbrowser.downloads

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import com.revivelabs.caspianbrowser.CaspianApplication
import com.revivelabs.caspianbrowser.R

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class TorrentTransferJobService : JobService() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeParams: JobParameters? = null
    private var engine: TorrentEngine? = null
    private var finished = false

    private val monitor = object : Runnable {
        override fun run() {
            val current = engine ?: return
            if (!current.hasActiveTransfers()) {
                finishJob()
            } else {
                mainHandler.postDelayed(this, CHECK_INTERVAL_MS)
            }
        }
    }

    override fun onStartJob(params: JobParameters): Boolean {
        activeParams = params
        finished = false
        TorrentTransferScheduler.markStarted()
        createNotificationChannel()
        setNotification(
            params,
            NOTIFICATION_ID,
            buildNotification(),
            JOB_END_NOTIFICATION_POLICY_REMOVE
        )

        val app = application as CaspianApplication
        engine = app.torrentEngine
        engine?.setListener {
            mainHandler.post {
                if (engine?.hasActiveTransfers() == false) finishJob()
            }
        }
        engine?.start()
        mainHandler.postDelayed(monitor, INITIAL_CHECK_MS)
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        mainHandler.removeCallbacks(monitor)
        engine?.setListener(null)
        engine?.pauseAllForInterruption()
        TorrentTransferScheduler.markStopped()
        activeParams = null
        return false
    }

    private fun finishJob() {
        if (finished) return
        finished = true
        mainHandler.removeCallbacks(monitor)
        engine?.setListener(null)
        engine?.pauseAllForInterruption()
        TorrentTransferScheduler.markStopped()
        activeParams?.let { jobFinished(it, false) }
        activeParams = null
        stopSelf()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.torrent_transfer_channel),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }
    }

    private fun buildNotification(): Notification {
        val pauseIntent = PendingIntent.getBroadcast(
            this,
            NOTIFICATION_ID,
            Intent(this, TorrentTransferActionReceiver::class.java).setAction(
                TorrentTransferActionReceiver.ACTION_PAUSE_ALL
            ),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pauseAction = Notification.Action.Builder(
            android.R.drawable.ic_media_pause,
            getString(R.string.torrent_pause_all),
            pauseIntent
        ).build()
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(getString(R.string.torrent_transfer_title))
            .setContentText(getString(R.string.torrent_transfer_message))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(pauseAction)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "caspian_torrent_transfers"
        private const val NOTIFICATION_ID = 4102
        private const val INITIAL_CHECK_MS = 2_000L
        private const val CHECK_INTERVAL_MS = 5_000L
    }
}
