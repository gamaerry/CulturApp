package com.culturapp.view.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

@Composable
fun CarruselFotos(
    urls: List<String>,
    modifier: Modifier = Modifier
) {
    if (urls.isEmpty()) return

    val estado = rememberPagerState(pageCount = { urls.size })

    Box(modifier = modifier) {
        HorizontalPager(
            state = estado,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) { pagina ->
            AsyncImage(
                model = urls[pagina],
                contentDescription = "Foto ${pagina + 1} de ${urls.size}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (urls.size > 1) {
            Text(
                text = "${estado.currentPage + 1}/${urls.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}
