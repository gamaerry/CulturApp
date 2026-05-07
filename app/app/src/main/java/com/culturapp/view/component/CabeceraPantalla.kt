package com.culturapp.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.culturapp.R
import com.culturapp.view.theme.VinoPrimario

@Composable
fun CabeceraPantalla(contenido: @Composable ColumnScope.() -> Unit = {}) {
    // Mantiene la misma altura que antes (screenWidth × 154/1440) pero sin distorsión:
    // el PNG natural (1440×77) se recorta horizontalmente para llenar ese alto.
    val anchoDp = LocalConfiguration.current.screenWidthDp.dp
    val alturaPleca = anchoDp * (154f / 1440f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VinoPrimario)
    ) {
        Image(
            painter = painterResource(R.drawable.pleca),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaPleca),
            contentScale = ContentScale.Crop
        )
        contenido()
    }
}
