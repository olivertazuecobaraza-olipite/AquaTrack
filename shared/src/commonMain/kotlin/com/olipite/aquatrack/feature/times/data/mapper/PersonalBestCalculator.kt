package com.olipite.aquatrack.feature.times.data.mapper

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import kotlin.time.Duration

/**
 * Calcula el Personal Best por modalidad (estilo + distancia): marca como PB la
 * marca de menor tiempo de cada grupo. Si hay empate en el mínimo, todas las
 * marcas con ese tiempo se consideran PB.
 *
 * Lógica pura y sin estado (patrón Strategy sencillo), aplicada por el
 * repositorio al leer, ya que `esPersonalBest` es derivado y no se persiste
 * (docs/01_my_times §3). Al ser puro, se testea sin driver de BD.
 */
internal object PersonalBestCalculator {

    fun mark(marcas: List<Marca>): List<Marca> {
        if (marcas.isEmpty()) return marcas

        val bestByModality: Map<Pair<Estilo, Int>, Duration> =
            marcas.groupBy { it.estilo to it.distanciaMetros }
                .mapValues { (_, group) -> group.minOf { it.tiempo } }

        return marcas.map { marca ->
            val best = bestByModality.getValue(marca.estilo to marca.distanciaMetros)
            marca.copy(esPersonalBest = marca.tiempo == best)
        }
    }
}
