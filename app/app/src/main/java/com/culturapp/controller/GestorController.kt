package com.culturapp.controller

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.culturapp.model.data.Evento
import com.culturapp.model.data.Gestor
import com.culturapp.model.repository.EventoRepository
import com.culturapp.model.repository.GestorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class GestorController(app: Application) : AndroidViewModel(app) {

    private val gestorRepo = GestorRepository()
    private val eventoRepo = EventoRepository()

    val gestor = MutableStateFlow<Gestor?>(null)
    val cargando = MutableStateFlow(false)
    val error: MutableStateFlow<String?> = MutableStateFlow(null)
    val exito: MutableStateFlow<String?> = MutableStateFlow(null)

    fun cargarGestor(uid: String) {
        viewModelScope.launch {
            gestor.value = gestorRepo.obtenerGestor(uid)
        }
    }

    fun guardarGestor(nuevoGestor: Gestor, fotoUri: Uri?) {
        viewModelScope.launch {
            cargando.value = true
            try {
                val fotoUrl = if (fotoUri != null) {
                    val bytes = comprimirImagen(fotoUri)
                    gestorRepo.subirFotoPerfil(nuevoGestor.uid, bytes)
                } else {
                    nuevoGestor.fotoUrl
                }
                gestorRepo.guardarGestor(nuevoGestor.copy(fotoUrl = fotoUrl))
                gestor.value = nuevoGestor.copy(fotoUrl = fotoUrl)
                exito.value = "Perfil guardado correctamente"
            } catch (e: Exception) {
                error.value = "Error al guardar perfil: ${e.message}"
            } finally {
                cargando.value = false
            }
        }
    }

    fun guardarEvento(evento: Evento, fotosUris: List<Uri>) {
        viewModelScope.launch {
            cargando.value = true
            try {
                val idEvento = if (evento.id.isBlank()) {
                    eventoRepo.crearEvento(evento)
                } else {
                    eventoRepo.actualizarEvento(evento)
                    evento.id
                }
                val urlsFotos = fotosUris.mapIndexed { indice, uri ->
                    val bytes = comprimirImagen(uri)
                    gestorRepo.subirFotoEvento(idEvento, indice, bytes)
                }
                val fotosPrevias = if (fotosUris.isNotEmpty()) urlsFotos else evento.fotos
                if (urlsFotos.isNotEmpty()) {
                    eventoRepo.actualizarEvento(evento.copy(id = idEvento, fotos = fotosPrevias))
                }
                exito.value = "Tu evento está en revisión"
            } catch (e: Exception) {
                error.value = "Error al guardar evento: ${e.message}"
            } finally {
                cargando.value = false
            }
        }
    }

    fun eliminarEvento(id: String) {
        viewModelScope.launch {
            try {
                eventoRepo.eliminarEvento(id)
            } catch (e: Exception) {
                error.value = "Error al eliminar: ${e.message}"
            }
        }
    }

    private fun comprimirImagen(uri: Uri): ByteArray {
        val contexto = getApplication<Application>().applicationContext
        val inputStream = contexto.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        return out.toByteArray()
    }

    fun limpiarMensajes() {
        error.value = null
        exito.value = null
    }
}
