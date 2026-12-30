package com.example.projectpam.utils.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.projectpam.AplikasiClassMu
import com.example.projectpam.MainActivity
import com.example.projectpam.R
import com.example.projectpam.api.dto.FcmTokenRequest
import com.example.projectpam.model.local.SessionManager
import com.example.projectpam.model.local.security.SessionCryptoHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Service penerima Push Notification Firebase Cloud Messaging (REQ-DSN-4 & SRS 4.3).
 */
class ClassMuMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = applicationContext as? AplikasiClassMu ?: return
        serviceScope.launch {
            runCatching {
                val session = SessionManager(applicationContext, SessionCryptoHelper())
                    .sessionFlow
                    .first()
                if (!session.notificationsEnabled) return@launch
                val authToken = session.authToken
                if (!authToken.isNullOrBlank()) {
                    app.container.let {
                        com.example.projectpam.api.RetrofitApiClient
                            .createService()
                            .updateFcmToken("Bearer $authToken", FcmTokenRequest(token))
                    }
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val notificationsEnabled = runCatching {
            runBlocking(Dispatchers.IO) {
                SessionManager(applicationContext, SessionCryptoHelper())
                    .sessionFlow
                    .first()
                    .notificationsEnabled
            }
        }.getOrDefault(true)
        if (!notificationsEnabled) return

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: getString(R.string.app_tagline)

        showNotification(title, body, message.data["id_pengumuman"]?.hashCode() ?: System.currentTimeMillis().toInt())
    }

    private fun showNotification(title: String, body: String, notificationId: Int) {
        ensureNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = runCatching {
            BitmapFactory.decodeResource(resources, R.drawable.logo_classmu)
        }.getOrNull()

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_classmu)
            .setColor(ContextCompat.getColor(this, R.color.classmu_crimson))
            .apply {
                if (largeIcon != null) {
                    setLargeIcon(largeIcon)
                }
            }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(this).notify(notificationId, notification)
    }

    companion object {
        const val CHANNEL_ID = "classmu_broadcast_channel"

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pengumuman Perkuliahan ClassMU",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi pengumuman broadcast terbaru dari Dosen"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
