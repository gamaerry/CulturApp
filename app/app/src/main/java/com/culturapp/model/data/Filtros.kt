package com.culturapp.model.data

import kotlinx.serialization.Serializable

@Serializable
data class Filtros(
    val categorias: List<String> = emptyList(),
    val costo: String = "todos",
    val duracion: String = "cualquiera"
) {
    companion object {
        const val COSTO_TODOS = "todos"
        const val COSTO_GRATUITO = "gratuito"
        const val COSTO_DE_PAGO = "de_pago"

        const val DURACION_CUALQUIERA = "cualquiera"
        const val DURACION_MENOS_1H = "menos_1h"
        const val DURACION_1_3H = "1_3h"
        const val DURACION_MAS_3H = "mas_3h"
    }
}
