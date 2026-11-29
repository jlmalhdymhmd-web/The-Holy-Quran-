package com.example.notifications

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.remote.FirebaseRemoteControlManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AlQuranFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FirebaseRemoteControlManager.onNewFcmToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "القرآن الكريم"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: "إشعار جديد من تطبيق القرآن الكريم"
        val surahNumber = message.data["surah_number"]?.toIntOrNull()

        FirebaseRemoteControlManager.publishIncomingPush(
            title = title,
            body = body,
            surahNumber = surahNumber
        )

        ReminderScheduler.ensureChannel(applicationContext)
        if (!ReminderScheduler.hasNotificationPermission(applicationContext)) return

        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_FCM_TITLE, title)
            putExtra(EXTRA_FCM_BODY, body)
            if (surahNumber != null) {
                putExtra(EXTRA_FCM_SURAH, surahNumber)
            }
        }
        val notifId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt().coerceAtLeast(4000)
        val pendingTap = PendingIntent.getActivity(
            applicationContext,
            notifId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.FCM_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingTap)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
    }

    companion object {
        const val EXTRA_FCM_TITLE = "extra_fcm_title"
        const val EXTRA_FCM_BODY = "extra_fcm_body"
        const val EXTRA_FCM_SURAH = "extra_fcm_surah"
    }
}
