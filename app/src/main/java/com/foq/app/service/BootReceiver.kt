package com.foq.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.foq.app.data.FoqStore

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        FoqStore.init(context)
        try { MonitorService.sync(context) } catch (_: Exception) {}
    }
}
