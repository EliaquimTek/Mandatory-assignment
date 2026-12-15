package lk.tek.eliaquim.mandatoryassignment.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import lk.tek.eliaquim.mandatoryassignment.data.TareaRepository
import lk.tek.eliaquim.mandatoryassignment.data.model.Tarea
import lk.tek.eliaquim.mandatoryassignment.notification.NotificationHelper
import lk.tek.eliaquim.mandatoryassignment.widget.TareaWidget
import lk.tek.eliaquim.mandatoryassignment.worker.RecordatorioScheduler

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TareaRepository(application)

    val tareas: StateFlow<List<Tarea>> = repository.tareas

    init {
        RecordatorioScheduler.programar(application)
        actualizarNotificacion(alertar = false)
    }

    fun agregarTarea(texto: String) {
        if (texto.isNotBlank()) {
            repository.agregarTarea(texto)
            actualizarNotificacion(alertar = true)
        }
    }

    fun alternarCompletada(id: String) {
        repository.alternarCompletada(id)
        actualizarNotificacion(alertar = false)
    }

    fun eliminarTarea(id: String) {
        repository.eliminarTarea(id)
        actualizarNotificacion(alertar = false)
    }

    fun refrescarNotificacion(alertar: Boolean = false) {
        actualizarNotificacion(alertar)
    }

    fun recargar() {
        repository.recargar()
        actualizarNotificacion(alertar = false)
    }

    private fun actualizarNotificacion(alertar: Boolean) {
        val pendientes = repository.obtenerPendientes()
        NotificationHelper.actualizarNotificacionTareas(
            getApplication(),
            pendientes,
            alertar
        )
        viewModelScope.launch {
            TareaWidget().updateAll(getApplication())

        }
    }
}