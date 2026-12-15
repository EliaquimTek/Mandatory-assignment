package lk.tek.eliaquim.mandatoryassignment.data.local

import android.content.Context
import lk.tek.eliaquim.mandatoryassignment.data.model.Tarea
import lk.tek.eliaquim.mandatoryassignment.util.Constantes
import org.json.JSONArray
import org.json.JSONObject

class TareaLocalDataSource(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        Constantes.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun obtenerTareas(): List<Tarea> {
        val json = prefs.getString(Constantes.KEY_TAREAS, "[]")
        val array = JSONArray(json)
        val lista = mutableListOf<Tarea>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            lista.add(
                Tarea(
                    id = obj.getString("id"),
                    texto = obj.getString("texto"),
                    completada = obj.getBoolean("completada"),
                    fechaCreacion = obj.getLong("fechaCreacion")
                )
            )
        }
        return lista
    }

    fun guardarTareas(tareas: List<Tarea>) {
        val array = JSONArray()
        tareas.forEach { tarea ->
            val obj = JSONObject().apply {
                put("id", tarea.id)
                put("texto", tarea.texto)
                put("completada", tarea.completada)
                put("fechaCreacion", tarea.fechaCreacion)
            }
            array.put(obj)
        }

        prefs.edit().putString(Constantes.KEY_TAREAS, array.toString()).apply()
    }
}