package com.example.increasevolume

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val CHANNEL_ID = "volume_booster_channel"
    const val NOTIFICATION_ID   = 1

    fun build(context: Context, gainMb: Int): Notification {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Volume Booster",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Servicio de amplificación de audio activo"
            }
            manager.createNotificationChannel(channel)
        }

        // Intent para abrir la app al pulsar la notificación
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent de acción rápida "Desactivar" desde la notificación
        val stopIntent = Intent(context, VolumeBoosterService::class.java).apply {
            action = VolumeBoosterService.ACTION_BOOST_OFF
        }
        val stopPending = PendingIntent.getService(
            context, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Nivel en dB calculado del valor en milibelios
        val db = gainMb / 100

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Volume Boost activo")
            .setContentText("Amplificando +$db dB sobre el máximo del sistema")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_delete, "Desactivar", stopPending)
            .setOngoing(true)   // no se puede deslizar para cerrar
            .build()
    }

    // Actualiza la notificación en caliente cuando cambia la ganancia
    fun update(context: Context, gainMb: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(NOTIFICATION_ID, build(context, gainMb))
    }
}