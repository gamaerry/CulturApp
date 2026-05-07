package com.culturapp.view.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.culturapp.controller.AuthController
import com.culturapp.model.data.Gestor
import com.culturapp.model.repository.GestorRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaPerfilGestor(
    uidGestor: String,
    authController: AuthController,
    alEditar: () -> Unit
) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { GestorRepository() }
    var gestor by remember { mutableStateOf<Gestor?>(null) }
    var cargando by remember { mutableStateOf(true) }
    val estaAutenticado by authController.estaAutenticado.collectAsStateWithLifecycle()
    val esPropietario = estaAutenticado && authController.uidActual == uidGestor

    LaunchedEffect(uidGestor) {
        scope.launch {
            gestor = repo.obtenerGestor(uidGestor)
            cargando = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil del gestor") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        when {
            cargando -> CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            gestor == null -> Text("Gestor no encontrado", modifier = Modifier.padding(24.dp))
            else -> {
                val g = gestor!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (g.fotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = g.fotoUrl,
                            contentDescription = "Foto de ${g.nombreArtistico}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Text(g.nombreArtistico, style = MaterialTheme.typography.headlineMedium)

                    if (g.categorias.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            g.categorias.forEach { cat ->
                                AssistChip(onClick = {}, label = { Text(cat) })
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))

                    if (g.telefonos.isNotEmpty()) {
                        Text("Contacto telefónico", style = MaterialTheme.typography.labelLarge)
                        g.telefonos.forEach { tel ->
                            OutlinedButton(
                                onClick = {
                                    contexto.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel"))
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(tel) }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    if (g.correos.isNotEmpty()) {
                        Text("Correo electrónico", style = MaterialTheme.typography.labelLarge)
                        g.correos.forEach { mail ->
                            OutlinedButton(
                                onClick = {
                                    contexto.startActivity(
                                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$mail"))
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(mail) }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    if (g.sede.isNotBlank()) {
                        Text("Sede habitual", style = MaterialTheme.typography.labelLarge)
                        Text(g.sede, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                    }

                    if (esPropietario) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = alEditar,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Editar perfil") }
                    }
                }
            }
        }
    }
}
