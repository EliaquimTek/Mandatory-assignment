package lk.tek.eliaquim.mandatoryassignment.data.model

data class Tarea(
    val id: String,
    val texto: String,
    val completada: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)