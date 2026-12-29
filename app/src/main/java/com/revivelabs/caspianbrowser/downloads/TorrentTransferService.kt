package com.revivelabs.caspianbrowser.downloads

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Build
import androidx.annotation.RequiresApi
import com.revivelabs.caspianbrowser.CaspianApplication
import com.revivelabs.caspianbrowser.R

class TorrentTransferService : Service() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TorrentEngine? = null

    private val monitor = object : Runnable {
        override fun run() {
            val current = engine ?: return
            if (!current.hasActiveTransfers()) {
                stopSelf()
            } else {
                mainHandler.postDelayed(this, CHECK_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        TorrentTransferScheduler.markStarted()
        createNotificationChannel()
        startForeground(
            NOTIFICATION_ID,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )

        val app = application as CaspianApplication
        engine = app.torrentEngine
        engine?.setListener {
            mainHandler.post {
                if (engine?.hasActiveTransfers() == false) stopSelf(startId)
            }
        }
        engine?.start()
        mainHandler.removeCallbacks(monitor)
        mainHandler.postDelayed(monitor, INITIAL_CHECK_MS)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(monitor)
        engine?.setListener(null)
        engine?.pauseAllForInterruption()
        TorrentTransferScheduler.markStopped()
        super.onDestroy()
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onTimeout(startId: Int, fgsType: Int) {
        engine?.pauseAllForInterruption()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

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
