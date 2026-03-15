package com.example.cleanarch.core.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    // Unique ID for each notification shown
    private val notificationId = AtomicInteger(0)

    /**
     * Shows a system notification. [channelId] defaults to [NotificationChannels.CHANNEL_GENERAL_ID].
     * [intentClass] is the Activity to open when the notification is tapped.
     */
    @SuppressLint("MissingPermission")
    fun showNotification(
        title: String,
        body: String,
        channelId: String = NotificationChannels.CHANNEL_GENERAL_ID,
        intentClass: Class<*>? = null,
        data: Map<String, String> = emptyMap(),
    ) {
        // POST_NOTIFICATIONS permission only exists on API 33+.
        // On older devices notifications are always allowed — no runtime permission needed.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val pendingIntent = intentClass?.let {
            val intent = Intent(context, it).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                data.forEach { (k, v) -> putExtra(k, v) }
            }
            PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .apply { pendingIntent?.let { setContentIntent(it) } }
            .build()

        NotificationManagerCompat.from(context)
            .notify(notificationId.incrementAndGet(), notification)
    }
}
