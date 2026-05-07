package com.culturapp.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaColores = lightColorScheme(
    primary = VinoPrimario,
    onPrimary = TextoSobrePrimario,
    primaryContainer = VinoClaro,
    onPrimaryContainer = TextoSobrePrimario,
    secondary = GrisPizarra,
    onSecondary = TextoSobrePrimario,
    secondaryContainer = Gris100,
    onSecondaryContainer = TextoSobreSuperficie,
    tertiary = VinoSeleccion,
    onTertiary = TextoSobrePrimario,
    background = SuperficieClara,
    onBackground = TextoSobreSuperficie,
    surface = SuperficieClara,
    onSurface = TextoSobreSuperficie,
    surfaceVariant = Gris100,
    outline = Gris400,
    error = Rojo
)

@Composable
fun CulturAppTema(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaColores,
        typography = Tipografia,
        content = content
    )
}
