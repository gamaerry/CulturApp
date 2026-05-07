package com.culturapp.model.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint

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
