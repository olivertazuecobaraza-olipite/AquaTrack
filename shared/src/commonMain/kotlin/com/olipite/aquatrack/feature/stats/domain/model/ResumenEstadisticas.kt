package com.olipite.aquatrack.feature.stats.domain.model

import kotlin.time.Duration

/**
 * Resumen del conjunto filtrado (docs/02_my_stats §3): mejor tiempo (mínimo) y
 * promedio. `null` en ambos si el conjunto filtrado está vacío.
 */
data class ResumenEstadisticas(
    val mejorTiempo: Duration?,
    val promedio: Duration?,
)
