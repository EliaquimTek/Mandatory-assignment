package lk.tek.eliaquim.mandatoryassignment.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import lk.tek.eliaquim.mandatoryassignment.data.local.TareaLocalDataSource
import lk.tek.eliaquim.mandatoryassignment.data.model.Tarea
import java.util.UUID

class TareaRepository(context: Context) {

    private val local = TareaLocalDataSource(context)

    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val tareas: StateFlow<List<Tarea>> = _tareas.asStateFlow()

    init {
        recargar()
    }

    fun recargar() {
        _tareas.value = local.obtenerTareas()
    }

    fun agregarTarea(texto: String) {
        val nueva = Tarea(
            id = UUID.randomUUID().toString(),
            texto = texto.trim()
        )
        val listaActual = _tareas.value + nueva
        local.guardarTareas(listaActual)
        _tareas.value = listaActual
    }

    fun alternarCompletada(id: String) {
        val listaActual = _tareas.value.map { tarea ->
            if (tarea.id == id) tarea.copy(completada = !tarea.completada) else tarea
        }
        local.guardarTareas(listaActual)
        _tareas.value = listaActual
    }

    fun eliminarTarea(id: String) {
        val listaActual = _tareas.value.filterNot { it.id == id }
        local.guardarTareas(listaActual)
        _tareas.value = listaActual
    }

    fun obtenerPendientes(): List<Tarea> {
        return local.obtenerTareas().filter { !it.completada }
    }
}