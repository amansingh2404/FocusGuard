package com.focusguard.app

import android.app.*
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.focusguard.app.R
import dagger.hilt.android.HiltAndroidApp



@HiltAndroidApp
class FocusGuardApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_BLOCKING,
            getString(R.string.channel_blocking_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = getString(R.string.channel_blocking_desc) }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_BLOCKING = "channel_blocking"
    }
}
