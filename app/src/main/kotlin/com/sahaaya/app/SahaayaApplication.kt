package com.sahaaya.app

import android.app.Application
import com.sahaaya.firebase.messaging.SahaayaNotificationChannels
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point and the root of the Hilt object graph.
 *
 * Notification channels are created here rather than lazily on first alert.
 * Android will not deliver a notification to a channel that does not exist yet,
 * and the first alert this app ever sends is the one that matters most.
 */
@HiltAndroidApp
class SahaayaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        SahaayaNotificationChannels.createAll(this)
    }
}
