package com.culturapp.view.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.culturapp.controller.FiltrosController
import com.culturapp.controller.MapaController
import com.culturapp.view.component.BottomSheetEvento
import com.culturapp.view.component.CabeceraPantalla
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.foundation.layout.Column

private val MORELIA = LatLng(19.7028, -101.1924)

@Composable
fun PantallaMapa(
    alVerDetalle: (String) -> Unit,
    filtrosController: FiltrosController = viewModel()
) {
    val mapaController = remember {
        MapaController(filtrosRepo = filtrosController.obtenerRepo())
    }

    val marcadores by mapaController.marcadores.collectAsStateWithLifecycle()
    val eventoSeleccionado by mapaController.eventoSeleccionado.collectAsStateWithLifecycle()

    val camaraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(MORELIA, 13f)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CabeceraPantalla()
        Box(modifier = Modifier.weight(1f)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camaraState
            ) {
                marcadores.forEach { evento ->
                    val ubicacion = evento.ubicacion ?: return@forEach
                    Marker(
                        state = MarkerState(LatLng(ubicacion.latitude, ubicacion.longitude)),
                        title = evento.titulo,
                        snippet = evento.sede.ifBlank { evento.direccion },
                        onClick = {
                            mapaController.seleccionarEvento(evento)
                            false
                        }
                    )
                }
            }

            eventoSeleccionado?.let { evento ->
                BottomSheetEvento(
                    evento = evento,
                    alVerDetalle = alVerDetalle,
                    alCerrar = { mapaController.deseleccionarEvento() }
                )
            }
        }
    }
}
