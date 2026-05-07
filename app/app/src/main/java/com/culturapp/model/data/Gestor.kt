package com.culturapp.model.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint

data class Gestor(
    @DocumentId val uid: String = "",
    val nombreArtistico: String = "",
    val telefonos: List<String> = emptyList(),
    val correos: List<String> = emptyList(),
    val categorias: List<String> = emptyList(),
    val fotoUrl: String = "",
    val sede: String = "",
    val ubicacionSede: GeoPoint? = null
)
