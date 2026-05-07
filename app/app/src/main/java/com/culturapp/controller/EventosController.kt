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

class EventosController(
    private val eventoRepo: EventoRepository = EventoRepository(),
    private val filtrosRepo: FiltrosRepository
) : ViewModel() {

    private val _todos = MutableStateFlow<List<Evento>>(emptyList())
    private val _busqueda = MutableStateFlow("")

    val busqueda: StateFlow<String> = _busqueda

    val eventosFiltrados: StateFlow<List<Evento>> = combine(
        _todos,
        filtrosRepo.filtros,
        _busqueda
    ) { lista, filtros, texto ->
        lista
            .filter { it.estado == "aprobado" }
            .filter { !esPasado(it) }
            .filter { cumpleFiltros(it, filtros) }
            .filter { coincideBusqueda(it, texto) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cargando = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            eventoRepo.obtenerEventosAprobados().collect {
                _todos.value = it
                cargando.value = false
            }
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    private fun esPasado(evento: Evento): Boolean {
        val ahora = com.google.firebase.Timestamp.now()
        val fin = evento.fechaFin ?: run {
            if (evento.duracionMinutos > 0)
                com.google.firebase.Timestamp(
                    evento.fechaInicio.seconds + evento.duracionMinutos * 60L, 0
                )
            else return false
        }
        return fin < ahora
    }

    private fun cumpleFiltros(evento: Evento, filtros: Filtros): Boolean {
        if (filtros.categorias.isNotEmpty() && evento.categorias.none { it in filtros.categorias }) {
            return false
        }
        if (filtros.costo != Filtros.COSTO_TODOS && evento.costo != filtros.costo) {
            return false
        }
        if (filtros.duracion != Filtros.DURACION_CUALQUIERA) {
            val minutos = evento.duracionMinutos
            val ok = when (filtros.duracion) {
                Filtros.DURACION_MENOS_1H -> minutos in 1..59
                Filtros.DURACION_1_3H -> minutos in 60..180
                Filtros.DURACION_MAS_3H -> minutos > 180
                else -> true
            }
            if (!ok) return false
        }
        return true
    }

    private fun coincideBusqueda(evento: Evento, texto: String): Boolean {
        if (texto.isBlank()) return true
        val q = texto.lowercase()
        return evento.titulo.lowercase().contains(q) ||
            evento.descripcion.lowercase().contains(q) ||
            evento.categorias.any { it.lowercase().contains(q) } ||
            evento.sede.lowercase().contains(q)
    }
}
