package com.example.cleanarch.core.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

@Singleton
class FcmTokenManager @Inject constructor() {

    /**
     * Returns the current FCM registration token.
     * Send this token to your backend to target this device.
     */
    suspend fun getToken(): String = suspendCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token -> cont.resume(token) }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
    }

    /**
     * Called when FCM issues a new token. Send the new token to your backend.
     * Override point: replace the Log call with your own server sync logic.
     */
    fun onTokenRefreshed(token: String) {
        Log.d(TAG, "FCM token refreshed: $token")
        // TODO: send token to your server
    }

    private companion object {
        const val TAG = "FcmTokenManager"
    }
}
