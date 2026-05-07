package com.culturapp.model.repository

import com.culturapp.model.data.Gestor
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class GestorRepository {

    private val db = FirebaseFirestore.getInstance()
    private val coleccion = db.collection("gestores")
    private val almacenamiento = FirebaseStorage.getInstance()

    suspend fun obtenerGestor(uid: String): Gestor? {
        return coleccion.document(uid).get().await().toObject(Gestor::class.java)
    }

    suspend fun guardarGestor(gestor: Gestor) {
        coleccion.document(gestor.uid).set(gestor).await()
    }

    suspend fun subirFotoPerfil(uid: String, bytes: ByteArray): String {
        val ref = almacenamiento.reference.child("perfiles/$uid/foto.jpg")
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun subirFotoEvento(idEvento: String, indice: Int, bytes: ByteArray): String {
        val ref = almacenamiento.reference.child("eventos/$idEvento/$indice.jpg")
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }
}
