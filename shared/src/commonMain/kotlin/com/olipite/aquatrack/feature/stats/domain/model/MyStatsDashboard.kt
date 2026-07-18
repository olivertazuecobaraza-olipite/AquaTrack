package com.olipite.aquatrack.feature.stats.domain.model

/**
 * Resultado de agregar las marcas del usuario según un [FiltroEstadisticas]
 * (docs/02_my_stats §5, `getMyStats`).
 *
 * @property distanciasDisponibles Distancias con al menos una marca registrada,
 *   calculadas sobre **todas** las marcas del usuario (no sobre el conjunto ya
 *   filtrado): el selector de Distancia nunca debe perder opciones al filtrar
 *   por Estilo (spec §4).
 * @property serie Marcas que cumplen el filtro, ordenadas por fecha ascendente.
 * @property resumen Mejor tiempo y promedio del conjunto filtrado.
 */
data class MyStatsDashboard(
    val distanciasDisponibles: List<Int>,
    val serie: List<PuntoEvolucion>,
    val resumen: ResumenEstadisticas,
)
