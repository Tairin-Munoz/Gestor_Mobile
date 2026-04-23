package com.gestorplus.appgestor.core.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.gestorplus.appgestor.MainActivity
import com.gestorplus.appgestor.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "¡MENSAJE RECIBIDO!")
        Log.d(TAG, "De: ${remoteMessage.from}")

        // 1. Procesar datos (Data payload)
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Datos recibidos: ${remoteMessage.data}")
        }

        // 2. Procesar notificación visible (Notification payload)
        remoteMessage.notification?.let {
            Log.d(TAG, "Notificación recibida - Título: ${it.title}, Cuerpo: ${it.body}")
            sendNotification(it.title ?: "Gestor Plus", it.body ?: "")
        } ?: run {
            // Si llega solo data y la app está en foreground, podemos mostrarla manualmente
            val title = remoteMessage.data["title"] ?: "Gestor Plus"
            val body = remoteMessage.data["body"] ?: "Nuevo mensaje recibido"
            Log.d(TAG, "Notificación manual desde DATA - Título: $title")
            sendNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "Nuevo Token generado: $token")
    }

    private fun sendNotification(title: String, messageBody: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "fcm_default_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // IMPORTANTE: Crear el canal antes de construir la notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notificaciones Generales",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones de Gestor Plus"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_stat_ic_notification) // ASEGÚRATE QUE ESTE ICONO EXISTA
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)

        Log.d(TAG, "Mostrando notificación en pantalla...")
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }

    companion object {
        private const val TAG = "FCM_LOG"
    }
}
