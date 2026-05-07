package com.culturapp.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.culturapp.model.data.Evento
import com.culturapp.model.data.Filtros
import com.culturapp.model.repository.EventoRepository
import com.culturapp.model.repository.FiltrosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapaController(
    private val eventoRepo: EventoRepository = EventoRepository(),
    private val filtrosRepo: FiltrosRepository
) : ViewModel() {

    private val _todos = MutableStateFlow<List<Evento>>(emptyList())

    val marcadores: StateFlow<List<Evento>> = combine(_todos, filtrosRepo.filtros) { lista, filtros ->
        lista
            .filter { it.estado == "aprobado" }
            .filter { it.ubicacion != null }
            .filter { cumpleFiltros(it, filtros) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val eventoSeleccionado = MutableStateFlow<Evento?>(null)

    init {
        viewModelScope.launch {
            eventoRepo.obtenerEventosAprobados().collect { _todos.value = it }
        }
    }

    fun seleccionarEvento(evento: Evento) {
        eventoSeleccionado.value = evento
    }

    fun deseleccionarEvento() {
        eventoSeleccionado.value = null
    }

    private fun cumpleFiltros(evento: Evento, filtros: Filtros): Boolean {
        if (filtros.categorias.isNotEmpty() && evento.categorias.none { it in filtros.categorias }) return false
        if (filtros.costo != Filtros.COSTO_TODOS && evento.costo != filtros.costo) return false
        return true
    }
}
