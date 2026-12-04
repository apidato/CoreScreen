package com.ilmer.shellscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificacionListenerService : NotificationListenerService() {

    private val solicitudReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_SOLICITAR_NOTIFICACIONES) {
                notificarPaquetesActivos()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val filtro = IntentFilter(ACTION_SOLICITAR_NOTIFICACIONES)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(solicitudReceiver, filtro, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(solicitudReceiver, filtro)
        }
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(solicitudReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        notificarPaquetesActivos()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        notificarPaquetesActivos()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        notificarPaquetesActivos()
    }

    private fun notificarPaquetesActivos() {
        val activas = try {
            activeNotifications ?: emptyArray()
        } catch (_: Exception) {
            emptyArray()
        }

        val paquetes = activas
            .mapNotNull { it.packageName }
            .distinct()
            .let { ArrayList(it) }

        val intent = Intent(MainActivity.ACTION_NOTIFICACIONES_ACTUALIZADAS).apply {
            setPackage(packageName)
            putStringArrayListExtra(MainActivity.EXTRA_PAQUETES_ACTIVOS, paquetes)
        }
        sendBroadcast(intent)
    }

    companion object {
        const val ACTION_SOLICITAR_NOTIFICACIONES = "com.ilmer.shellscreen.SOLICITAR_NOTIFICACIONES"
    }
}