package com.culturapp.view.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import com.culturapp.view.component.coloresChipFiltro
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.culturapp.controller.AuthController
import com.culturapp.controller.FiltrosController
import com.culturapp.controller.GestorController
import com.culturapp.model.data.Evento
import com.culturapp.model.repository.EventoRepository
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import com.google.maps.android.compose.GoogleMap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaRegistroEvento(
    idEventoEditar: String?,
    alTerminar: () -> Unit,
    authController: AuthController = viewModel(),
    gestorController: GestorController = viewModel(),
    filtrosController: FiltrosController = viewModel()
) {
    val uid = authController.uidActual ?: return
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val cargando by gestorController.cargando.collectAsStateWithLifecycle()
    val exito by gestorController.exito.collectAsStateWithLifecycle()
    val error by gestorController.error.collectAsStateWithLifecycle()
    val categorias by filtrosController.categorias.collectAsStateWithLifecycle()

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var costo by remember { mutableStateOf("gratuito") }
    var duracion by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var sede by remember { mutableStateOf("") }
    var capacidad by remember { mutableStateOf("") }
    var clasificacion by remember { mutableStateOf("") }
    var enlaceWeb by remember { mutableStateOf("") }
    var categoriasSeleccionadas by remember { mutableStateOf(emptyList<String>()) }
    var fotosUris by remember { mutableStateOf(emptyList<Uri>()) }
    var fotosExistentes by remember { mutableStateOf(emptyList<String>()) }
    var ubicacionSeleccionada by remember { mutableStateOf<GeoPoint?>(null) }
    var fechaInicioMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var fechaFinMs by remember { mutableStateOf<Long?>(null) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var mostrarDatePickerFin by remember { mutableStateOf(false) }
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX")) }

    val launcherFotos = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val nuevas = (fotosUris + uris).take(6)
        fotosUris = nuevas
    }

    LaunchedEffect(idEventoEditar) {
        if (!idEventoEditar.isNullOrBlank()) {
            scope.launch {
                val repo = EventoRepository()
                repo.obtenerEventoPorId(idEventoEditar)?.let { ev ->
                    titulo = ev.titulo
                    descripcion = ev.descripcion
                    hora = ev.hora
                    costo = ev.costo
                    duracion = if (ev.duracionMinutos > 0) ev.duracionMinutos.toString() else ""
                    direccion = ev.direccion
                    sede = ev.sede
                    capacidad = ev.capacidad?.toString() ?: ""
                    clasificacion = ev.clasificacion
                    enlaceWeb = ev.enlaceWeb
                    categoriasSeleccionadas = ev.categorias
                    fotosExistentes = ev.fotos
                    ubicacionSeleccionada = ev.ubicacion
                    fechaInicioMs = ev.fechaInicio.seconds * 1000
                    fechaFinMs = ev.fechaFin?.let { it.seconds * 1000 }
                }
            }
        }
    }

    LaunchedEffect(exito) {
        if (exito != null) {
            snackbar.showSnackbar(exito!!)
            gestorController.limpiarMensajes()
            alTerminar()
        }
    }
    LaunchedEffect(error) {
        if (error != null) {
            snackbar.showSnackbar(error!!)
            gestorController.limpiarMensajes()
        }
    }

    if (mostrarDatePicker) {
        val estadoDatePicker = rememberDatePickerState(initialSelectedDateMillis = fechaInicioMs)
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoDatePicker.selectedDateMillis?.let { fechaInicioMs = it }
                    mostrarDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = estadoDatePicker) }
    }

    if (mostrarDatePickerFin) {
        val estadoDatePickerFin = rememberDatePickerState(
            initialSelectedDateMillis = fechaFinMs ?: fechaInicioMs
        )
        DatePickerDialog(
            onDismissRequest = { mostrarDatePickerFin = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoDatePickerFin.selectedDateMillis?.let { fechaFinMs = it }
                    mostrarDatePickerFin = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePickerFin = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = estadoDatePickerFin) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (idEventoEditar == null) "Registrar evento" else "Editar evento") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título del evento *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6
            )

            Box {
                OutlinedTextField(
                    value = formatoFecha.format(Date(fechaInicioMs)),
                    onValueChange = {},
                    label = { Text("Fecha del evento *") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    enabled = false
                )
                Box(modifier = Modifier.matchParentSize().clickable { mostrarDatePicker = true })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = fechaFinMs?.let { formatoFecha.format(Date(it)) } ?: "",
                        onValueChange = {},
                        label = { Text("Fecha de fin (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        enabled = false
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { mostrarDatePickerFin = true })
                }
                if (fechaFinMs != null) {
                    IconButton(onClick = { fechaFinMs = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpiar fecha de fin")
                    }
                }
            }

            OutlinedTextField(
                value = hora,
                onValueChange = { hora = it },
                label = { Text("Hora (ej. 18:00)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Costo: ", style = MaterialTheme.typography.bodyMedium)
                RadioButton(selected = costo == "gratuito", onClick = { costo = "gratuito" })
                Text("Gratuito")
                RadioButton(selected = costo == "de_pago", onClick = { costo = "de_pago" })
                Text("De pago")
            }

            OutlinedTextField(
                value = duracion,
                onValueChange = { duracion = it },
                label = { Text("Duración (minutos)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = sede,
                onValueChange = { sede = it },
                label = { Text("Sede o espacio") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = capacidad,
                onValueChange = { capacidad = it },
                label = { Text("Capacidad de personas (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = clasificacion,
                onValueChange = { clasificacion = it },
                label = { Text("Clasificación (opcional, ej. Todas las edades)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = enlaceWeb,
                onValueChange = { enlaceWeb = it },
                label = { Text("Enlace web (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Categorías *", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { cat ->
                    FilterChip(
                        selected = cat in categoriasSeleccionadas,
                        onClick = {
                            categoriasSeleccionadas = if (cat in categoriasSeleccionadas) {
                                categoriasSeleccionadas - cat
                            } else {
                                categoriasSeleccionadas + cat
                            }
                        },
                        label = { Text(cat) },
                        colors = coloresChipFiltro()
                    )
                }
            }

            Text("Fotos (máximo 6)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(fotosUris) { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = "Foto del evento",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).border(1.dp, MaterialTheme.colorScheme.outline)
                    )
                }
                if (fotosUris.size < 6 && fotosExistentes.size + fotosUris.size < 6) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .border(1.dp, MaterialTheme.colorScheme.primary)
                                .clickable { launcherFotos.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Agregar fotos")
                        }
                    }
                }
            }

            Text("Ubicación en el mapa *", style = MaterialTheme.typography.labelLarge)
            Text(
                "Toca el mapa para marcar la ubicación del evento",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val camaraState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(
                    ubicacionSeleccionada?.let { LatLng(it.latitude, it.longitude) }
                        ?: LatLng(19.7028, -101.1924),
                    13f
                )
            }
            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                cameraPositionState = camaraState,
                onMapClick = { latLng ->
                    ubicacionSeleccionada = GeoPoint(latLng.latitude, latLng.longitude)
                }
            ) {
                ubicacionSeleccionada?.let { geo ->
                    Marker(
                        state = MarkerState(LatLng(geo.latitude, geo.longitude)),
                        title = "Ubicación del evento"
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            val esValido = titulo.isNotBlank() &&
                descripcion.isNotBlank() &&
                categoriasSeleccionadas.isNotEmpty() &&
                ubicacionSeleccionada != null

            Button(
                onClick = {
                    val evento = Evento(
                        id = idEventoEditar ?: "",
                        titulo = titulo,
                        descripcion = descripcion,
                        fechaInicio = Timestamp(fechaInicioMs / 1000, 0),
                        fechaFin = fechaFinMs?.let { Timestamp(it / 1000, 0) },
                        hora = hora,
                        categorias = categoriasSeleccionadas,
                        costo = costo,
                        duracionMinutos = duracion.toIntOrNull() ?: 0,
                        fotos = fotosExistentes,
                        ubicacion = ubicacionSeleccionada,
                        direccion = direccion,
                        sede = sede,
                        capacidad = capacidad.toIntOrNull(),
                        clasificacion = clasificacion,
                        enlaceWeb = enlaceWeb,
                        uidGestor = uid,
                        estado = "pendiente"
                    )
                    gestorController.guardarEvento(evento, fotosUris)
                },
                enabled = esValido && !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                else Text(if (idEventoEditar == null) "Publicar evento" else "Actualizar evento")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
