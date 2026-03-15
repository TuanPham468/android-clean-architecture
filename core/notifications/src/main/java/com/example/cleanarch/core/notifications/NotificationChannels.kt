package com.example.cleanarch.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService

object NotificationChannels {

    const val CHANNEL_GENERAL_ID = "cleanarch_general"
    const val CHANNEL_NOTES_ID = "cleanarch_notes"

    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService<NotificationManager>() ?: return

        val generalChannel = NotificationChannel(
            CHANNEL_GENERAL_ID,
            "General",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "General app notifications"
        }

        val notesChannel = NotificationChannel(
            CHANNEL_NOTES_ID,
            "Notes",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifications related to notes updates"
        }

        manager.createNotificationChannels(listOf(generalChannel, notesChannel))
    }
}
