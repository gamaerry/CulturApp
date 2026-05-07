package com.culturapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.culturapp.navegacion.DetalleEvento
import com.culturapp.navegacion.Inicio
import com.culturapp.navegacion.NavegacionPrincipal
import com.culturapp.view.theme.CulturAppTema

import android.graphics.Color as AndroidColor
import com.culturapp.view.theme.VinoPrimario
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val colorVino = VinoPrimario.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(colorVino)
        )
        val initialKey = resolverIntent(intent)
        setContent {
            CulturAppTema {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavegacionPrincipal(initialKey = initialKey)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Para manejar App Links cuando la app ya está abierta, se reinicia la actividad
        // dado que launchMode="singleTop" — el intent actualizado se procesará al recrear
    }

    private fun resolverIntent(intent: Intent) = when {
        intent.action == Intent.ACTION_VIEW &&
            intent.data?.host == "v0-culturapp-android-app-links-f098u04t3.vercel.app" &&
            intent.data?.pathSegments?.firstOrNull() == "evento" -> {
            val id = intent.data?.pathSegments?.getOrNull(1).orEmpty()
            if (id.isNotBlank()) DetalleEvento(id) else Inicio
        }
        else -> Inicio
    }
}
