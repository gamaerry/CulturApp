package com.culturapp.controller

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthController(app: Application) : AndroidViewModel(app) {

    private val auth = FirebaseAuth.getInstance()

    val estaAutenticado = MutableStateFlow(auth.currentUser != null)
    val uidActual: String? get() = auth.currentUser?.uid
    val cargando = MutableStateFlow(false)
    val error: MutableStateFlow<String?> = MutableStateFlow(null)

    fun obtenerClienteGoogleSignIn(activity: Activity) = GoogleSignIn.getClient(
        activity,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()
    )

    fun autenticarConGoogle(idToken: String) {
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            try {
                val credencial = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credencial).await()
                estaAutenticado.value = true
            } catch (e: Exception) {
                error.value = "Error al iniciar sesión: ${e.message}"
            } finally {
                cargando.value = false
            }
        }
    }

    fun cerrarSesion(activity: Activity) {
        viewModelScope.launch {
            auth.signOut()
            obtenerClienteGoogleSignIn(activity).signOut().await()
            estaAutenticado.value = false
        }
    }

    fun limpiarError() {
        error.value = null
    }

    companion object {
        // Reemplazar con el Web client ID de la consola de Firebase
        const val WEB_CLIENT_ID = "490278045776-n622srpfn8aoufr35fvm4onrrme71jci.apps.googleusercontent.com"
    }
}
