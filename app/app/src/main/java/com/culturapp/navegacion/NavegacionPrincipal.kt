package com.culturapp.navegacion

import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import com.culturapp.view.theme.VinoPrimario
import com.culturapp.view.theme.TextoSobrePrimario
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.culturapp.controller.AuthController
import com.culturapp.view.screen.PantallaConfiguracion
import com.culturapp.view.screen.PantallaDetalleEvento
import com.culturapp.view.screen.PantallaGestor
import com.culturapp.view.screen.PantallaInicio
import com.culturapp.view.screen.PantallaMapa
import com.culturapp.view.screen.PantallaPerfilGestor
import com.culturapp.view.screen.PantallaRegistroEvento
import com.culturapp.view.screen.PantallaRegistroGestor

@Composable
fun NavegacionPrincipal(
    initialKey: NavKey = Inicio,
    authController: AuthController = viewModel()
) {
    val backStack = rememberNavBackStack(initialKey)
    val estaAutenticado by authController.estaAutenticado.collectAsStateWithLifecycle()

    val destinoActual = backStack.lastOrNull()

    val destinosBottomNav = buildList {
        add(Inicio)
        add(Mapa)
        if (estaAutenticado) add(GestorEventos)
        add(Configuracion)
    }

    val mostrarBottomNav = destinoActual is Inicio ||
        destinoActual is Mapa ||
        destinoActual is GestorEventos ||
        destinoActual is Configuracion

    Scaffold(
        bottomBar = {
            if (mostrarBottomNav) {
                val coloresItem = NavigationBarItemDefaults.colors(
                    selectedIconColor = VinoPrimario,
                    selectedTextColor = TextoSobrePrimario,
                    indicatorColor = TextoSobrePrimario,
                    unselectedIconColor = TextoSobrePrimario.copy(alpha = 0.6f),
                    unselectedTextColor = TextoSobrePrimario.copy(alpha = 0.6f)
                )
                NavigationBar(containerColor = VinoPrimario) {
                    NavigationBarItem(
                        selected = destinoActual is Inicio,
                        onClick = {
                            backStack.clear()
                            backStack.add(Inicio)
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") },
                        colors = coloresItem
                    )
                    NavigationBarItem(
                        selected = destinoActual is Mapa,
                        onClick = {
                            backStack.clear()
                            backStack.add(Mapa)
                        },
                        icon = { Icon(Icons.Default.LocationOn, contentDescription = "Mapa") },
                        label = { Text("Mapa") },
                        colors = coloresItem
                    )
                    if (estaAutenticado) {
                        NavigationBarItem(
                            selected = destinoActual is GestorEventos,
                            onClick = {
                                backStack.clear()
                                backStack.add(GestorEventos)
                            },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Mis Eventos") },
                            label = { Text("Mis Eventos") },
                            colors = coloresItem
                        )
                    }
                    NavigationBarItem(
                        selected = destinoActual is Configuracion,
                        onClick = {
                            backStack.clear()
                            backStack.add(Configuracion)
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Configuración") },
                        label = { Text("Config.") },
                        colors = coloresItem
                    )
                }
            }
        }
    ) { paddingValues ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.padding(
                start = paddingValues.calculateStartPadding(LayoutDirection.Ltr),
                end = paddingValues.calculateEndPadding(LayoutDirection.Ltr),
                bottom = paddingValues.calculateBottomPadding()
            ),
            entryProvider = entryProvider {
                entry<Inicio> {
                    PantallaInicio(
                        alVerDetalle = { id -> backStack.add(DetalleEvento(id)) },
                        authController = authController
                    )
                }
                entry<Mapa> {
                    PantallaMapa(
                        alVerDetalle = { id -> backStack.add(DetalleEvento(id)) }
                    )
                }
                entry<DetalleEvento> { clave ->
                    PantallaDetalleEvento(
                        idEvento = clave.idEvento,
                        alVerMapa = {
                            backStack.clear()
                            backStack.add(Mapa)
                        },
                        alVerPerfilGestor = { uid -> backStack.add(PerfilGestor(uid)) },
                        alRegresar = { backStack.removeLastOrNull() }
                    )
                }
                entry<Configuracion> {
                    PantallaConfiguracion(
                        authController = authController,
                        alIniciarSesion = { backStack.add(RegistroGestor) }
                    )
                }
                entry<RegistroGestor> {
                    PantallaRegistroGestor(
                        alTerminar = {
                            backStack.removeLastOrNull()
                            if (estaAutenticado) backStack.add(GestorEventos)
                        }
                    )
                }
                entry<GestorEventos> {
                    PantallaGestor(
                        authController = authController,
                        alRegistrarEvento = { backStack.add(RegistroEvento()) },
                        alEditarEvento = { id -> backStack.add(RegistroEvento(id)) }
                    )
                }
                entry<RegistroEvento> { clave ->
                    PantallaRegistroEvento(
                        idEventoEditar = clave.idEvento,
                        alTerminar = { backStack.removeLastOrNull() }
                    )
                }
                entry<PerfilGestor> { clave ->
                    PantallaPerfilGestor(
                        uidGestor = clave.uidGestor,
                        authController = authController,
                        alEditar = { backStack.add(RegistroGestor) },
                        alRegresar = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}
