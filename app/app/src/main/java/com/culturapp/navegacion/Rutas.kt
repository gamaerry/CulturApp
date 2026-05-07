package com.culturapp.navegacion

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Inicio : NavKey

@Serializable
data object Mapa : NavKey

@Serializable
data object Configuracion : NavKey

@Serializable
data class DetalleEvento(val idEvento: String) : NavKey

@Serializable
data object RegistroGestor : NavKey

@Serializable
data class RegistroEvento(val idEvento: String? = null) : NavKey

@Serializable
data class PerfilGestor(val uidGestor: String) : NavKey

@Serializable
data object GestorEventos : NavKey
