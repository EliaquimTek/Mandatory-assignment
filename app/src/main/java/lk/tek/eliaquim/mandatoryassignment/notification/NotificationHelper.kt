package lk.tek.eliaquim.mandatoryassignment.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import lk.tek.eliaquim.mandatoryassignment.R
import lk.tek.eliaquim.mandatoryassignment.data.model.Tarea
import lk.tek.eliaquim.mandatoryassignment.ui.MainActivity
import lk.tek.eliaquim.mandatoryassignment.util.Constantes

object NotificationHelper {

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                Constantes.CANAL_ID,
                Constantes.CANAL_NOMBRE,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Recordatorios de tareas pendientes"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    fun actualizarNotificacionTareas(
        context: Context,
        tareasPendientes: List<Tarea>,
        alertar: Boolean = false
    ) {
        crearCanal(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Si no hay pendientes, se elimina la notificación
        if (tareasPendientes.isEmpty()) {
            manager.cancel(Constantes.NOTIFICACION_ID)
            return
        }

        // Si queremos que vuelva a sonar (al agregar tarea o cada hora),
        // cancelamos primero para forzar el heads-up del sistema.
        if (alertar) {
            manager.cancel(Constantes.NOTIFICACION_ID)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val estilo = NotificationCompat.InboxStyle()
            .setBigContentTitle("Tareas pendientes (${tareasPendientes.size})")
        tareasPendientes.take(5).forEach { estilo.addLine("• ${it.texto}") }
        if (tareasPendientes.size > 5) {
            estilo.setSummaryText("y ${tareasPendientes.size - 5} más...")
        }

        val notificacion = NotificationCompat.Builder(context, Constantes.CANAL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ Tienes ${tareasPendientes.size} tarea(s) pendiente(s)")
            .setContentText(tareasPendientes.first().texto)
            .setStyle(estilo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)              // No se desliza fácilmente para quitar
            .setOnlyAlertOnce(false)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(Constantes.NOTIFICACION_ID, notificacion)
    }
}