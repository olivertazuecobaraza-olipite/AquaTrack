package com.olipite.aquatrack.feature.stats.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo

/**
 * Filtro de la pantalla de estadísticas (docs/02_my_stats §3). `null` en
 * cualquier campo significa "Todos": no restringe por ese eje. Ambos filtros
 * se aplican en AND (spec §4).
 */
data class FiltroEstadisticas(
    val distanciaMetros: Int? = null,
    val estilo: Estilo? = null,
)
