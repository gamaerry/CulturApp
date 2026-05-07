package com.culturapp.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.culturapp.controller.AuthController
import com.culturapp.controller.EventosController
import com.culturapp.controller.FiltrosController
import com.culturapp.view.component.CabeceraPantalla
import com.culturapp.view.component.EstadoVacio
import com.culturapp.view.component.EventoCard

@Composable
fun PantallaInicio(
    alVerDetalle: (String) -> Unit,
    authController: AuthController,
    filtrosController: FiltrosController = viewModel()
) {
    val eventosController = remember {
        EventosController(filtrosRepo = filtrosController.obtenerRepo())
    }

    val eventos by eventosController.eventosFiltrados.collectAsStateWithLifecycle()
    val busqueda by eventosController.busqueda.collectAsStateWithLifecycle()
    val cargando by eventosController.cargando.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        CabeceraPantalla {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { eventosController.actualizarBusqueda(it) },
                placeholder = { Text("Buscar eventos…", color = Color.White.copy(alpha = 0.6f)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White.copy(alpha = 0.8f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                    cursorColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.12f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f)
                )
            )
        }

        when {
            cargando -> EstadoVacio("Cargando eventos…")
            eventos.isEmpty() -> EstadoVacio(
                "Sin eventos disponibles",
                descripcion = "Intenta cambiar los filtros o vuelve más tarde"
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(eventos, key = { it.id }) { evento ->
                    EventoCard(
                        evento = evento,
                        alTocar = alVerDetalle
                    )
                }
            }
        }
    }
}
