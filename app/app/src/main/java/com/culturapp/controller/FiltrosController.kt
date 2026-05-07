package com.culturapp.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.culturapp.model.data.Filtros
import com.culturapp.model.repository.FiltrosRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FiltrosController(app: Application) : AndroidViewModel(app) {

    private val repo = FiltrosRepository(app.applicationContext)

    val filtros: StateFlow<Filtros> get() = _filtros
    private val _filtros = MutableStateFlow(Filtros())

    val categorias: StateFlow<List<String>> get() = _categorias
    private val _categorias = MutableStateFlow<List<String>>(emptyList())

    init {
        viewModelScope.launch {
            repo.filtros.collect { _filtros.value = it }
        }
        cargarCategorias()
    }

    fun guardar(filtros: Filtros) {
        viewModelScope.launch { repo.guardarFiltros(filtros) }
    }

    fun limpiar() {
        viewModelScope.launch { repo.limpiarFiltros() }
    }

    private fun cargarCategorias() {
        FirebaseFirestore.getInstance()
            .collection("categorias")
            .get()
            .addOnSuccessListener { snapshot ->
                _categorias.value = snapshot.documents.mapNotNull { it.getString("nombre") }
            }
    }

    fun obtenerRepo() = repo
}
