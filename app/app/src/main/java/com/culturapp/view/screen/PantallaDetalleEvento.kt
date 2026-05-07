package com.culturapp.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.culturapp.model.data.Evento
import com.culturapp.model.repository.EventoRepository
import com.culturapp.view.component.CarruselFotos
import com.culturapp.view.component.compartirEvento
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleEvento(
    idEvento: String,
    alVerMapa: () -> Unit,
    alVerPerfilGestor: (String) -> Unit
) {
    val contexto = LocalContext.current
    val repo = remember { EventoRepository() }
    val scope = rememberCoroutineScope()
    var evento by remember { mutableStateOf<Evento?>(null) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(idEvento) {
        scope.launch {
            evento = repo.obtenerEventoPorId(idEvento)
            cargando = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(evento?.titulo ?: "Detalle") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        when {
            cargando -> CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            evento == null -> Text("Evento no encontrado", modifier = Modifier.padding(24.dp))
            else -> {
                val ev = evento!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    CarruselFotos(urls = ev.fotos)

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(ev.titulo, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(4.dp))

                        if (ev.categorias.isNotEmpty()) {
                            Text(
                                ev.categorias.joinToString(" • "),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))

                        InfoFila("Fecha", formatearFecha(ev.fechaInicio.toDate()))
                        if (ev.fechaFin != null) {
                            InfoFila("Hasta", formatearFecha(ev.fechaFin.toDate()))
                        }
                        if (ev.hora.isNotBlank()) InfoFila("Hora", ev.hora)
                        if (ev.sede.isNotBlank()) InfoFila("Sede", ev.sede)
                        if (ev.direccion.isNotBlank()) InfoFila("Dirección", ev.direccion)
                        InfoFila("Costo", if (ev.costo == "gratuito") "Gratuito" else "De pago")
                        if (ev.duracionMinutos > 0) {
                            InfoFila("Duración", "${ev.duracionMinutos} minutos")
                        }
                        if (ev.capacidad != null) {
                            InfoFila("Capacidad", "${ev.capacidad} personas")
                        }
                        if (ev.clasificacion.isNotBlank()) {
                            InfoFila("Clasificación", ev.clasificacion)
                        }
                        if (ev.enlaceWeb.isNotBlank()) {
                            InfoFila("Más info", ev.enlaceWeb)
                        }

                        if (ev.descripcion.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            Text("Descripción", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(ev.descripcion, style = MaterialTheme.typography.bodyLarge)
                        }

                        if (ev.uidGestor.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { alVerPerfilGestor(ev.uidGestor) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Ver perfil del gestor") }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { compartirEvento(contexto, ev.id) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Compartir") }
                            if (ev.ubicacion != null) {
                                OutlinedButton(
                                    onClick = alVerMapa,
                                    modifier = Modifier.weight(1f)
                                ) { Text("Ver en mapa") }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoFila(etiqueta: String, valor: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            "$etiqueta: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatearFecha(fecha: Date): String =
    SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "MX")).format(fecha)
