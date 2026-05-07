package com.culturapp.view.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.culturapp.controller.AuthController
import com.culturapp.controller.GestorController
import com.culturapp.model.data.Evento
import com.culturapp.model.repository.EventoRepository
import com.culturapp.view.component.EstadoVacio
import com.culturapp.model.data.estaTerminado
import com.culturapp.view.theme.Amarillo
import com.culturapp.view.theme.GrisPizarra
import com.culturapp.view.theme.Rojo
import com.culturapp.view.theme.TextoSobrePrimario
import com.culturapp.view.theme.TextoSobreSuperficie
import com.culturapp.view.theme.Verde
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGestor(
    authController: AuthController,
    alRegistrarEvento: () -> Unit,
    alEditarEvento: (String) -> Unit,
    gestorController: GestorController = viewModel()
) {
    val uid = authController.uidActual ?: return
    val repo = remember { EventoRepository() }
    var eventos by remember { mutableStateOf(emptyList<Evento>()) }
    var eventoAEliminar by remember { mutableStateOf<Evento?>(null) }
    var eventoRechazo by remember { mutableStateOf<Evento?>(null) }

    LaunchedEffect(uid) {
        try {
            repo.obtenerEventosDeGestor(uid).collect { eventos = it }
        } catch (_: Exception) { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis eventos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = alRegistrarEvento,
                icon = { Icon(Icons.Default.Add, contentDescription = "Nuevo evento") },
                text = { Text("Nuevo evento") }
            )
        }
    ) { padding ->
        if (eventos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    "Sin eventos registrados",
                    descripcion = "Toca + para registrar tu primer evento",
                    modifier = Modifier.weight(1f)
                )
                FooterAyuda()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(eventos, key = { it.id }) { evento ->
                    EventoGestorCard(
                        evento = evento,
                        alEditar = { alEditarEvento(evento.id) },
                        alEliminar = { eventoAEliminar = evento },
                        alVerRechazo = { eventoRechazo = evento }
                    )
                }
                item { FooterAyuda() }
            }
        }
    }

    eventoAEliminar?.let { ev ->
        AlertDialog(
            onDismissRequest = { eventoAEliminar = null },
            title = { Text("Eliminar evento") },
            text = { Text("¿Eliminar \"${ev.titulo}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    gestorController.eliminarEvento(ev.id)
                    eventoAEliminar = null
                }) { Text("Eliminar", color = Rojo) }
            },
            dismissButton = {
                TextButton(onClick = { eventoAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    eventoRechazo?.let { ev ->
        AlertDialog(
            onDismissRequest = { eventoRechazo = null },
            title = { Text("Motivo de rechazo") },
            text = {
                Text(ev.motivoRechazo.ifBlank { "Sin motivo especificado." })
            },
            confirmButton = {
                TextButton(onClick = { eventoRechazo = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun FooterAyuda() {
    val contexto = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))
        Text(
            "¿Ocupas ayuda personalizada?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(
                    Intent.EXTRA_EMAIL,
                    arrayOf("gamaerry@gmail.com", "gamaerry.dev@gmail.com")
                )
                putExtra(Intent.EXTRA_SUBJECT, "Ayuda personalizada - CulturApp")
            }
            contexto.startActivity(Intent.createChooser(intent, "Enviar correo"))
        }) {
            Text("Escríbenos")
        }
    }
}

@Composable
private fun EventoGestorCard(
    evento: Evento,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
    alVerRechazo: () -> Unit
) {
    val estadoEfectivo = if (evento.estado == "aprobado" && evento.estaTerminado())
        "terminado" else evento.estado

    val (colorEstado, etiquetaEstado, textoEstado) = when (estadoEfectivo) {
        "aprobado"  -> Triple(Verde,       "Aprobado",    TextoSobrePrimario)
        "rechazado" -> Triple(Rojo,        "Rechazado",   TextoSobrePrimario)
        "terminado" -> Triple(GrisPizarra, "Terminado",   TextoSobrePrimario)
        else        -> Triple(Amarillo,    "En revisión", TextoSobreSuperficie)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(evento.titulo, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = colorEstado
                    ) {
                        Text(
                            etiquetaEstado,
                            style = MaterialTheme.typography.labelMedium,
                            color = textoEstado,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (estadoEfectivo == "rechazado" && evento.motivoRechazo.isNotBlank()) {
                        Spacer(Modifier.width(4.dp))
                        TextButton(onClick = alVerRechazo) { Text("Ver motivo") }
                    }
                }
            }
            IconButton(onClick = alEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar evento")
            }
            IconButton(onClick = alEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar evento", tint = Rojo)
            }
        }
    }
}
