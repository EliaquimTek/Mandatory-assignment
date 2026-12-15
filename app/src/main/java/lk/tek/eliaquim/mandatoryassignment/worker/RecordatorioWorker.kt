package lk.tek.eliaquim.mandatoryassignment.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import lk.tek.eliaquim.mandatoryassignment.data.local.TareaLocalDataSource
import lk.tek.eliaquim.mandatoryassignment.notification.NotificationHelper

class RecordatorioWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val local = TareaLocalDataSource(applicationContext)
        val pendientes = local.obtenerTareas().filter { !it.completada }

        NotificationHelper.actualizarNotificacionTareas(
            context = applicationContext,
            tareasPendientes = pendientes,
            alertar = true
        )
        return Result.success()
    }
}