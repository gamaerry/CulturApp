package com.culturapp.model.repository

import com.culturapp.model.data.Evento
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class EventoRepository {

    private val db = FirebaseFirestore.getInstance()
    private val coleccion = db.collection("eventos")
    private val almacenamiento = FirebaseStorage.getInstance()

    fun obtenerEventosAprobados(): Flow<List<Evento>> = callbackFlow {
        val listener = coleccion
            .whereEqualTo("estado", "aprobado")
            .orderBy("fechaInicio")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val eventos = snapshot?.toObjects(Evento::class.java) ?: emptyList()
                trySend(eventos)
            }
        awaitClose { listener.remove() }
    }

    fun obtenerEventosDeGestor(uid: String): Flow<List<Evento>> = callbackFlow {
        val listener = coleccion
            .whereEqualTo("uidGestor", uid)
            .orderBy("fechaInicio")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val eventos = snapshot?.toObjects(Evento::class.java) ?: emptyList()
                trySend(eventos)
            }
        awaitClose { listener.remove() }
    }

    suspend fun obtenerEventoPorId(id: String): Evento? {
        return coleccion.document(id).get().await().toObject(Evento::class.java)
    }

    suspend fun crearEvento(evento: Evento): String {
        val ref = coleccion.add(evento.copy(estado = "pendiente")).await()
        return ref.id
    }

    suspend fun actualizarEvento(evento: Evento) {
        coleccion.document(evento.id).set(evento.copy(estado = "pendiente")).await()
    }

    suspend fun eliminarEvento(id: String) {
        // Las fotos van primero: las reglas de Storage consultan el evento para saber de quién son
        val ref = almacenamiento.reference.child("eventos/$id")
        try {
            val items = ref.listAll().await()
            items.items.forEach { it.delete().await() }
        } catch (_: Exception) {
            // Si no hay fotos, ignorar
        }
        coleccion.document(id).delete().await()
    }
}
