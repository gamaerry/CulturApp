package com.culturapp.view.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.culturapp.controller.AuthController
import com.culturapp.controller.FiltrosController
import com.culturapp.model.data.Filtros
import com.google.android.gms.auth.api.signin.GoogleSignIn

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaConfiguracion(
    authController: AuthController,
    alIniciarSesion: () -> Unit,
    filtrosController: FiltrosController = viewModel()
) {
    val contexto = LocalContext.current
    val estaAutenticado by authController.estaAutenticado.collectAsStateWithLifecycle()
    val filtrosGuardados by filtrosController.filtros.collectAsStateWithLifecycle()
    val categorias by filtrosController.categorias.collectAsStateWithLifecycle()

    var filtrosTemp by remember(filtrosGuardados) { mutableStateOf(filtrosGuardados) }

    val launherSignIn = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        GoogleSignIn.getSignedInAccountFromIntent(resultado.data)
            .addOnSuccessListener { cuenta ->
                cuenta.idToken?.let { authController.autenticarConGoogle(it) }
            }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = { Text("Configuración") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text("Filtros de eventos", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            Text("Categorías", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { cat ->
                    FilterChip(
                        selected = cat in filtrosTemp.categorias,
                        onClick = {
                            filtrosTemp = if (cat in filtrosTemp.categorias) {
                                filtrosTemp.copy(categorias = filtrosTemp.categorias - cat)
                            } else {
                                filtrosTemp.copy(categorias = filtrosTemp.categorias + cat)
                            }
                        },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Costo", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Filtros.COSTO_TODOS to "Todos",
                    Filtros.COSTO_GRATUITO to "Gratuito",
                    Filtros.COSTO_DE_PAGO to "De pago"
                ).forEach { (valor, etiqueta) ->
                    FilterChip(
                        selected = filtrosTemp.costo == valor,
                        onClick = { filtrosTemp = filtrosTemp.copy(costo = valor) },
                        label = { Text(etiqueta) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Duración", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Filtros.DURACION_CUALQUIERA to "Cualquiera",
                    Filtros.DURACION_MENOS_1H to "< 1 hora",
                    Filtros.DURACION_1_3H to "1–3 horas",
                    Filtros.DURACION_MAS_3H to "> 3 horas"
                ).forEach { (valor, etiqueta) ->
                    FilterChip(
                        selected = filtrosTemp.duracion == valor,
                        onClick = { filtrosTemp = filtrosTemp.copy(duracion = valor) },
                        label = { Text(etiqueta) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { filtrosController.guardar(filtrosTemp) },
                    modifier = Modifier.weight(1f)
                ) { Text("Guardar filtros") }
                OutlinedButton(
                    onClick = {
                        filtrosController.limpiar()
                        filtrosTemp = Filtros()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Limpiar") }
            }

            Spacer(Modifier.height(24.dp))
            Text("Cuenta de gestor", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            if (estaAutenticado) {
                OutlinedButton(
                    onClick = { authController.cerrarSesion(contexto as android.app.Activity) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cerrar sesión") }
            } else {
                Button(
                    onClick = {
                        val cliente = authController.obtenerClienteGoogleSignIn(contexto as android.app.Activity)
                        launherSignIn.launch(cliente.signInIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Iniciar sesión como gestor") }
            }
        }
    }
}
