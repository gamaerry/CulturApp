package com.culturapp.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size as TamanoCoil
import com.culturapp.R
import com.culturapp.view.theme.VinoPrimario
import kotlin.math.roundToInt

@Composable
fun CabeceraPantalla() {
    val densidad = LocalDensity.current
    val anchoPx = with(densidad) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    val altoPx = (anchoPx * 16f / 300f).roundToInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(VinoPrimario)
        )
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(R.raw.pleca)
                .decoderFactory(SvgDecoder.Factory())
                .size(TamanoCoil(anchoPx, altoPx))
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )
    }
}
