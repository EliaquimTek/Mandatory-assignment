package lk.tek.eliaquim.mandatoryassignment.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import lk.tek.eliaquim.mandatoryassignment.util.Constantes
import java.util.concurrent.TimeUnit

object RecordatorioScheduler {

    fun programar(context: Context) {
        val solicitud = PeriodicWorkRequestBuilder<RecordatorioWorker>(
            1, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            Constantes.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            solicitud
        )
    }
}