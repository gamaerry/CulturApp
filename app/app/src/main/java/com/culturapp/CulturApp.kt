package com.culturapp

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings

class CulturApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Configuración de Firestore
        try {
            val firestore = FirebaseFirestore.getInstance()
            val settings = firestoreSettings {
                setLocalCacheSettings(persistentCacheSettings {
                    setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                })
            }
            firestore.firestoreSettings = settings
        } catch (e: Exception) {
            // Si ya se inicializó (por ejemplo, en un test o por un repo), 
            // no podemos cambiar los settings, así que solo lo ignoramos
            // para evitar que la app crashee.
        }
    }
}
