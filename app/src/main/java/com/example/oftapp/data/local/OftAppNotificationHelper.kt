package com.example.oftapp.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.oftapp.MainActivity
import com.example.oftapp.R

/**
 * Helper para emitir notificaciones locales reales al publicar, recibir o actualizar
 * un resultado oftalmológico. Al tocar la notificación se abre directamente el detalle
 * del examen correspondiente.
 */
object OftAppNotificationHelper {

    const val CHANNEL_ID = "oftapp_resultados_channel"
    const val CHANNEL_NAME = "Resultados Oftalmológicos"
    const val EXTRA_NAVIGATE_DETALLE = "extra_navigate_detalle"
    const val EXTRA_EXAMEN_ID = "extra_examen_id"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas clínicas cuando se publica o actualiza un examen oftalmológico"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun mostrarNotificacionResultado(
        context: Context,
        examenId: String = "EXAM-2026-001",
        titulo: String = "Nuevo resultado oftalmológico disponible",
        mensaje: String = "Toca para revisar el informe clínico del examen $examenId."
    ): Boolean {
        crearCanal(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NAVIGATE_DETALLE, true)
            putExtra(EXTRA_EXAMEN_ID, examenId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            examenId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_offtapp)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(
            (System.currentTimeMillis() % 100000).toInt(),
            notification
        )
        return true
    }
}
