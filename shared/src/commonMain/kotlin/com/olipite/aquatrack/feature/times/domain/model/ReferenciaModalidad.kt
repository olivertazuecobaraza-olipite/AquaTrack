package com.olipite.aquatrack.feature.times.domain.model

import kotlin.time.Duration

/**
 * Referencia de rendimiento de una modalidad (estilo + distancia): mejor marca
 * (Personal Best) y tiempo promedio, usadas por el cronómetro (docs/03_timer §5)
 * mientras se nada. `null` en cualquiera de los dos campos indica que aún no hay
 * marcas de esa modalidad (la UI muestra "—", no bloquea cronometrar).
 */
data class ReferenciaModalidad(
    val personalBest: Duration?,
    val promedio: Duration?,
)
