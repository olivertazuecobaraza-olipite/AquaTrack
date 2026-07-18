package com.olipite.aquatrack.feature.stats.presentation

import com.olipite.aquatrack.feature.stats.domain.model.FiltroEstadisticas
import com.olipite.aquatrack.feature.stats.domain.model.PuntoEvolucion
import com.olipite.aquatrack.feature.stats.domain.model.ResumenEstadisticas

/**
 * Estado de UI de Mis Estadísticas (docs/02_my_stats §3/§6). Distingue el
 * vacío **global** ([Empty], sin ninguna marca — filtros deshabilitados) del
 * vacío **por filtro** (`Content` con `serie` vacía pero `distanciasDisponibles`
 * no vacía — los selectores siguen activos, spec §6): ambos casos comparten la
 * misma forma de "sin puntos que graficar" pero se distinguen por si existen
 * opciones de filtro reales, no por un estado adicional.
 */
sealed interface MyStatsUiState {

    data object Loading : MyStatsUiState

    data class Content(
        val filtro: FiltroEstadisticas,
        val distanciasDisponibles: List<Int>,
        val serie: List<PuntoEvolucion>,
        val resumen: ResumenEstadisticas,
    ) : MyStatsUiState

    /** Sin ninguna marca registrada todavía (independiente del filtro). */
    data object Empty : MyStatsUiState

    data object Error : MyStatsUiState
}
