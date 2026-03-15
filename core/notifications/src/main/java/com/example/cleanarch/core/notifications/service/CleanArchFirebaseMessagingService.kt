package com.example.cleanarch.core.notifications.service

import android.util.Log
import com.example.cleanarch.core.notifications.FcmTokenManager
import com.example.cleanarch.core.notifications.NotificationChannels
import com.example.cleanarch.core.notifications.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CleanArchFirebaseMessagingService : FirebaseMessagingService() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var tokenManager: FcmTokenManager

    /**
     * Called when a message is received while the app is in the foreground.
     * FCM automatically displays the notification when the app is in the background.
     *
     * Payload convention:
     *   notification.title / notification.body → shown as-is
     *   data["channel"] → optional channel override (e.g. "cleanarch_notes")
     */
    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "Message received from: ${message.from}")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: return  // nothing to show

        val body = message.notification?.body
            ?: message.data["body"]
            ?: ""

        val channelId = message.data["channel"]
            ?: NotificationChannels.CHANNEL_GENERAL_ID

        notificationHelper.showNotification(
            title = title,
            body = body,
            channelId = channelId,
            data = message.data,
        )
    }

    /**
     * Called when a new FCM token is generated (first launch, token rotation, etc.).
     * Forward the token to your server so it can target this device.
     */
    override fun onNewToken(token: String) {
        tokenManager.onTokenRefreshed(token)
    }

    private companion object {
        const val TAG = "FCMService"
    }
}
