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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import com.culturapp.view.component.coloresChipFiltro
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.culturapp.controller.AuthController
import com.culturapp.controller.FiltrosController
import com.culturapp.controller.GestorController
import com.culturapp.model.data.Gestor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaRegistroGestor(
    alTerminar: () -> Unit,
    authController: AuthController = viewModel(),
    gestorController: GestorController = viewModel(),
    filtrosController: FiltrosController = viewModel()
) {
    val uid = authController.uidActual ?: return

    val cargando by gestorController.cargando.collectAsStateWithLifecycle()
    val exito by gestorController.exito.collectAsStateWithLifecycle()
    val error by gestorController.error.collectAsStateWithLifecycle()
    val gestorExistente by gestorController.gestor.collectAsStateWithLifecycle()
    val categorias by filtrosController.categorias.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }

    var nombreArtistico by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var sede by remember { mutableStateOf("") }
    var categoriasSeleccionadas by remember { mutableStateOf(emptyList<String>()) }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    val launcherFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> fotoUri = uri }

    LaunchedEffect(uid) { gestorController.cargarGestor(uid) }

    LaunchedEffect(gestorExistente) {
        gestorExistente?.let { g ->
            nombreArtistico = g.nombreArtistico
            telefono = g.telefonos.firstOrNull() ?: ""
            correo = g.correos.firstOrNull() ?: ""
            sede = g.sede
            categoriasSeleccionadas = g.categorias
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil de gestor") },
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { launcherFoto.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val foto = fotoUri?.toString() ?: gestorExistente?.fotoUrl
                if (foto != null) {
                    AsyncImage(
                        model = foto,
                        contentDescription = "Foto de perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("+ Foto", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = nombreArtistico,
                onValueChange = { if (it.length <= 60) nombreArtistico = it },
                label = { Text("Nombre artístico *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("${nombreArtistico.length}/60") }
            )

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = sede,
                onValueChange = { sede = it },
                label = { Text("Sede o espacio habitual") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))
            Text("Categorías artísticas *", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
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

            Spacer(Modifier.height(16.dp))

            val esValido = nombreArtistico.isNotBlank() &&
                telefono.isNotBlank() &&
                correo.isNotBlank() &&
                categoriasSeleccionadas.isNotEmpty() &&
                (fotoUri != null || gestorExistente?.fotoUrl?.isNotBlank() == true)

            Button(
                onClick = {
                    val gestor = Gestor(
                        uid = uid,
                        nombreArtistico = nombreArtistico,
                        telefonos = listOf(telefono),
                        correos = listOf(correo),
                        categorias = categoriasSeleccionadas,
                        sede = sede,
                        fotoUrl = gestorExistente?.fotoUrl ?: ""
                    )
                    gestorController.guardarGestor(gestor, fotoUri)
                },
                enabled = esValido && !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                else Text("Guardar perfil")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
