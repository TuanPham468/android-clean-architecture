package com.example.cleanarch

import android.app.Application
import com.example.cleanarch.core.notifications.NotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CleanArchApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
    }
}
