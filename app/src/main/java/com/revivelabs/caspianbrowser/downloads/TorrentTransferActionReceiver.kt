package com.revivelabs.caspianbrowser.downloads

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TorrentTransferActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == ACTION_PAUSE_ALL) {
            TorrentTransferScheduler.cancel(context)
        }
    }

    companion object {
        const val ACTION_PAUSE_ALL = "com.revivelabs.caspianbrowser.action.PAUSE_TORRENTS"
    }
}
