package com.example.pizzeriaapp.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.pizzeriaapp.MainActivity

object Notificaciones {

    const val CANAL = "luigis_pizza_avisos"

    fun crearCanal(contexto: Context) {
        val canal = NotificationChannel(
            CANAL,
            "Avisos de Luigi's Pizza",
            NotificationManager.IMPORTANCE_HIGH
        )
        contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun construir(contexto: Context, titulo: String, texto: String, icono: Int): Notification {
        val abrirApp = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(contexto, CANAL)
            .setSmallIcon(icono)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(Notification.BigTextStyle().bigText(texto))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
    }

    fun mostrar(contexto: Context, id: Int, titulo: String, texto: String) {
        crearCanal(contexto)
        val notificacion = construir(contexto, titulo, texto, android.R.drawable.ic_dialog_info)
        contexto.getSystemService(NotificationManager::class.java).notify(id, notificacion)
    }

    fun estanActivadas(contexto: Context): Boolean {
        return contexto.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }
}
