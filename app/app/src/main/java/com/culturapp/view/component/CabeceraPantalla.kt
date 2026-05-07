package com.culturapp.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.culturapp.R
import com.culturapp.view.theme.VinoPrimario

@Composable
fun CabeceraPantalla(
    alRegresar: (() -> Unit)? = null,
    contenido: @Composable (ColumnScope.() -> Unit)? = null
) {
    // Mantiene la misma altura que antes (screenWidth × 154/1440) pero sin distorsión:
    // el PNG natural (1440×77) se recorta horizontalmente para llenar ese alto.
    val anchoDp = LocalConfiguration.current.screenWidthDp.dp
    val alturaPleca = anchoDp * (154f / 1440f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VinoPrimario)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaPleca),
            contentAlignment = Alignment.CenterStart
        ) {
            Image(
                painter = painterResource(R.drawable.pleca),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(alturaPleca),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (alRegresar != null) {
                    IconButton(onClick = alRegresar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White
                        )
                    }
                }
            }
        }
        contenido?.invoke(this)
    }
}
