package com.culturapp.model.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import java.util.Calendar

data class Evento(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val fechaInicio: Timestamp = Timestamp.now(),
    val fechaFin: Timestamp? = null,
    val hora: String = "",
    val categorias: List<String> = emptyList(),
    val costo: String = "gratuito",
    val duracionMinutos: Int = 0,
    val fotos: List<String> = emptyList(),
    val ubicacion: GeoPoint? = null,
    val direccion: String = "",
    val sede: String = "",
    val capacidad: Int? = null,
    val clasificacion: String = "",
    val enlaceWeb: String = "",
    val tags: List<String> = emptyList(),
    val uidGestor: String = "",
    val estado: String = "pendiente",
    val motivoRechazo: String = ""
)

fun Evento.estaTerminado(): Boolean {
    val ahora = Timestamp.now()
    val fin = fechaFin ?: if (duracionMinutos > 0)
        Timestamp(fechaInicio.seconds + duracionMinutos * 60L, 0)
    else {
        val cal = Calendar.getInstance().apply {
            timeInMillis = fechaInicio.seconds * 1000
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        Timestamp(cal.timeInMillis / 1000, 0)
    }
    return fin < ahora
}
