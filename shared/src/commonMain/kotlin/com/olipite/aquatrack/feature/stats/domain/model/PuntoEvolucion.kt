package com.olipite.aquatrack.feature.stats.domain.model

import kotlinx.datetime.LocalDate

/** Un punto del gráfico de evolución: una marca situada en el tiempo (docs/02_my_stats §3). */
data class PuntoEvolucion(
    val fecha: LocalDate,
    val segundos: Double,
)
