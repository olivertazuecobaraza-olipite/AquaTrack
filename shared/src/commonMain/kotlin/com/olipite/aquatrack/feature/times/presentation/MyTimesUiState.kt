package com.olipite.aquatrack.feature.times.presentation

import com.olipite.aquatrack.feature.times.domain.model.KpiResumen
import com.olipite.aquatrack.feature.times.domain.model.Marca

/**
 * Estado de UI de la pantalla Mis Tiempos, modelado como estado finito
 * (rules.md §3.5): se consume con `when` exhaustivo. Los cuatro estados
 * obligatorios de una pantalla con datos: [Loading], [Content], [Empty], [Error].
 *
 * El saludo (nombreUsuario/equipo) también viaja en [Empty] para que la cabecera
 * se renderice cuando el usuario aún no tiene marcas (los KPIs muestran "—").
 */
sealed interface MyTimesUiState {

    /** Datos en tránsito: la UI muestra skeleton. */
    data object Loading : MyTimesUiState

    /** Hay marcas registradas: dashboard completo. */
    data class Content(
        val nombreUsuario: String,
        val equipo: String?,
        val kpis: KpiResumen,
        val sesionesRecientes: List<Marca>,
    ) : MyTimesUiState

    /** Sin marcas: cabecera + estado vacío; KPIs a "—". */
    data class Empty(
        val nombreUsuario: String,
        val equipo: String?,
    ) : MyTimesUiState

    /** Fallo de carga: mensaje con reintentar, sin datos parciales. */
    data object Error : MyTimesUiState
}
