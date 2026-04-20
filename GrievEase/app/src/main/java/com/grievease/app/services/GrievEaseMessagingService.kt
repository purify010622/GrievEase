package com.grievease.app.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.activities.ComplaintDetailActivity
import com.grievease.app.activities.ChatActivity
import com.grievease.app.activities.StudentMainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * STEP 8 — FirebaseMessaging Service
 *
 * FCM payload format expected from server:
 * {
 *   "notification": { "title": "...", "body": "..." },
 *   "data": {
 *     "type": "status_update" | "message" | "announcement",
 *     "complaintId": "...",
 *     "screen": "complaint_detail" | "chat" | "home"
 *   }
 * }
 */
class GrievEaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG               = "FCMService"
        const val CHANNEL_COMPLAINTS        = "channel_complaints"
        const val CHANNEL_MESSAGES          = "channel_messages"
        const val CHANNEL_ANNOUNCEMENTS     = "channel_announcements"
        const val NOTIFICATION_ID_COMPLAINT = 1001
        const val NOTIFICATION_ID_MESSAGE   = 1002
        const val NOTIFICATION_ID_ANNOUNCE  = 1003
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")

        // Save token and register with backend in background
        val app = application as GrievEaseApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.tokenManager.saveFcmToken(token)
                // Only push to server if user is logged in
                if (app.tokenManager.isLoggedIn()) {
                    val repo = com.grievease.app.repository.AuthRepository(
                        com.grievease.app.network.RetrofitClient.apiService,
                        app.tokenManager
                    )
                    repo.registerFcmToken(token)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to register FCM token: ${e.message}")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "FCM received: ${remoteMessage.data}")

        // Ensure notification channels exist
        createNotificationChannels()

        val title      = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "GrievEase"
        val body       = remoteMessage.notification?.body  ?: remoteMessage.data["body"] ?: ""
        val type       = remoteMessage.data["type"] ?: "general"
        val complaintId = remoteMessage.data["complaintId"]
        val screen     = remoteMessage.data["screen"] ?: "home"

        when (type) {
            "status_update" -> showComplaintNotification(title, body, complaintId, screen)
            "message"       -> showMessageNotification(title, body, complaintId)
            "announcement"  -> showAnnouncementNotification(title, body)
            else            -> showGeneralNotification(title, body)
        }
    }

    // ── Notification Builders ─────────────────────────────────────────────────

    private fun showComplaintNotification(title: String, body: String, complaintId: String?, screen: String) {
        val intent = if (complaintId != null && screen == "complaint_detail") {
            Intent(this, ComplaintDetailActivity::class.java).apply {
                putExtra("complaint_id", complaintId)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        } else {
            Intent(this, StudentMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }

        showNotification(
            notificationId = NOTIFICATION_ID_COMPLAINT + (complaintId?.hashCode() ?: 0),
            channelId      = CHANNEL_COMPLAINTS,
            title          = title,
            body           = body,
            intent         = intent,
            iconRes        = R.drawable.ic_notification
        )
    }

    private fun showMessageNotification(title: String, body: String, complaintId: String?) {
        val intent = if (complaintId != null) {
            Intent(this, ChatActivity::class.java).apply {
                putExtra("complaint_id", complaintId)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        } else {
            Intent(this, StudentMainActivity::class.java)
        }

        showNotification(
            notificationId = NOTIFICATION_ID_MESSAGE + (complaintId?.hashCode() ?: 0),
            channelId      = CHANNEL_MESSAGES,
            title          = title,
            body           = body,
            intent         = intent,
            iconRes        = R.drawable.ic_notification,
            vibrate        = true
        )
    }

    private fun showAnnouncementNotification(title: String, body: String) {
        val intent = Intent(this, StudentMainActivity::class.java).apply {
            putExtra("open_tab", "notifications")
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        showNotification(
            notificationId = NOTIFICATION_ID_ANNOUNCE,
            channelId      = CHANNEL_ANNOUNCEMENTS,
            title          = title,
            body           = body,
            intent         = intent,
            iconRes        = R.drawable.ic_notification
        )
    }

    private fun showGeneralNotification(title: String, body: String) {
        val intent = Intent(this, StudentMainActivity::class.java)
        showNotification(
            notificationId = System.currentTimeMillis().toInt(),
            channelId      = CHANNEL_COMPLAINTS,
            title          = title,
            body           = body,
            intent         = intent,
            iconRes        = R.drawable.ic_notification
        )
    }

    private fun showNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
        intent: Intent,
        iconRes: Int,
        vibrate: Boolean = false
    ) {
        val pendingIntent = PendingIntent.getActivity(
            this, notificationId, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (vibrate) {
            notificationBuilder.setVibrate(longArrayOf(0, 500, 200, 500))
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notificationBuilder.build())
    }

    // ── Channel Creation (required for Android O+) ────────────────────────────
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channels = listOf(
            NotificationChannel(
                CHANNEL_COMPLAINTS,
                "Complaint Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Notifications for complaint status changes" },

            NotificationChannel(
                CHANNEL_MESSAGES,
                "Chat Messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "New chat messages from faculty/admin"
                enableVibration(true)
            },

            NotificationChannel(
                CHANNEL_ANNOUNCEMENTS,
                "Announcements",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Campus announcements from admin" }
        )

        channels.forEach { manager.createNotificationChannel(it) }
    }
}
