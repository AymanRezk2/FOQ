package com.foq.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.foq.app.data.FoqStore
import com.foq.app.data.LocaleHelper

class FoqApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FoqStore.init(this)
        createChannels()
    }

    fun createChannels() {
        val ctx = LocaleHelper.wrap(this)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel("foq_monitor", ctx.getString(R.string.ch_monitor), NotificationManager.IMPORTANCE_MIN)
        )
        nm.createNotificationChannel(
            NotificationChannel("foq_alerts", ctx.getString(R.string.ch_alerts), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }
}
