package com.culturapp.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.culturapp.model.data.Evento
import com.culturapp.view.theme.VinoSeleccion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventoCard(
    evento: Evento,
    alTocar: (String) -> Unit,
    modifier: Modifier = Modifier,
    alFiltrarCategoria: ((String) -> Unit)? = null,
    alFiltrarCosto: ((String) -> Unit)? = null
) {
    val descripcionAccesibilidad = "Evento: ${evento.titulo}, ${evento.costo}"
    Card(
        onClick = { alTocar(evento.id) },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = descripcionAccesibilidad },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        if (evento.fotos.isNotEmpty()) {
            AsyncImage(
                model = evento.fotos.first(),
                contentDescription = "Foto del evento ${evento.titulo}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = evento.titulo,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatearFecha(evento.fechaInicio.toDate()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (evento.sede.isNotBlank()) {
                Text(
                    text = evento.sede,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (evento.costo == "gratuito") {
                    SuggestionChip(
                        onClick = { alFiltrarCosto?.invoke("gratuito") },
                        label = { Text("Gratuito", style = MaterialTheme.typography.labelMedium) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = VinoSeleccion.copy(alpha = 0.14f),
                            labelColor = VinoSeleccion
                        )
                    )
                }
                evento.categorias.take(2).forEach { cat ->
                    SuggestionChip(
                        onClick = { alFiltrarCategoria?.invoke(cat) },
                        label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }
    }
}

private fun formatearFecha(fecha: Date): String =
    SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "MX")).format(fecha)
