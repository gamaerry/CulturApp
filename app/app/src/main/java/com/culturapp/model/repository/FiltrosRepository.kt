package com.culturapp.model.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.culturapp.model.data.Filtros
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filtros_usuario")

class FiltrosRepository(private val context: Context) {

    private val claveFiltros = stringPreferencesKey("filtros_usuario")

    val filtros: Flow<Filtros> = context.dataStore.data.map { preferencias ->
        val json = preferencias[claveFiltros]
        if (json != null) {
            try {
                Json.decodeFromString(json)
            } catch (_: Exception) {
                Filtros()
            }
        } else {
            Filtros()
        }
    }

    suspend fun guardarFiltros(filtros: Filtros) {
        context.dataStore.edit { preferencias ->
            preferencias[claveFiltros] = Json.encodeToString(filtros)
        }
    }

    suspend fun limpiarFiltros() {
        context.dataStore.edit { preferencias ->
            preferencias.remove(claveFiltros)
        }
    }
}
