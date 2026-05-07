package com.culturapp.view.component

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.culturapp.model.data.Evento

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetEvento(
    evento: Evento,
    alVerDetalle: (String) -> Unit,
    alCerrar: () -> Unit
) {
    val contexto = LocalContext.current
    val estadoSheet = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = estadoSheet
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            if (evento.fotos.isNotEmpty()) {
                AsyncImage(
                    model = evento.fotos.first(),
                    contentDescription = "Foto del evento",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(height = 160.dp, width = 0.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(evento.titulo, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                text = evento.sede.ifBlank { evento.direccion },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (evento.costo == "gratuito") {
                Text("Entrada gratuita", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { alVerDetalle(evento.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver detalle")
                }
                OutlinedButton(
                    onClick = { compartirEvento(contexto, evento.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Compartir")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

fun compartirEvento(context: Context, idEvento: String) {
    val url = "https://v0-culturapp-android-app-links-f098u04t3.vercel.app/evento/$idEvento"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, url)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir evento"))
}
