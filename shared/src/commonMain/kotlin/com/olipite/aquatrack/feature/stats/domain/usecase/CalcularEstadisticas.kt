package com.olipite.aquatrack.feature.stats.domain.usecase

import com.olipite.aquatrack.feature.stats.domain.model.FiltroEstadisticas
import com.olipite.aquatrack.feature.stats.domain.model.MyStatsDashboard
import com.olipite.aquatrack.feature.stats.domain.model.PuntoEvolucion
import com.olipite.aquatrack.feature.stats.domain.model.ResumenEstadisticas
import com.olipite.aquatrack.feature.times.domain.model.Marca
import kotlin.time.Duration

/**
 * Agrega las marcas del usuario según el [FiltroEstadisticas] vigente
 * (docs/02_my_stats §4): aplica el filtro en AND, ordena la serie por fecha
 * ascendente y calcula mejor tiempo (mínimo) y promedio del conjunto filtrado.
 *
 * Lógica pura y sin estado (patrón Strategy sencillo, igual que
 * [com.olipite.aquatrack.feature.times.data.mapper.PersonalBestCalculator]):
 * no depende de repositorios, por eso se testea sin fakes de I/O.
 */
class CalcularEstadisticas {

    operator fun invoke(marcas: List<Marca>, filtro: FiltroEstadisticas): MyStatsDashboard {
        val distanciasDisponibles = marcas.map { it.distanciaMetros }.distinct().sorted()

        val filtradas = marcas.filter { marca ->
            (filtro.distanciaMetros == null || marca.distanciaMetros == filtro.distanciaMetros) &&
                (filtro.estilo == null || marca.estilo == filtro.estilo)
        }.sortedBy { it.fecha }

        val tiempos = filtradas.map { it.tiempo }

        return MyStatsDashboard(
            distanciasDisponibles = distanciasDisponibles,
            serie = filtradas.map { PuntoEvolucion(fecha = it.fecha, segundos = it.tiempo.toSeconds()) },
            resumen = ResumenEstadisticas(
                mejorTiempo = tiempos.minOrNull(),
                promedio = tiempos.average(),
            ),
        )
    }

    private fun Duration.toSeconds(): Double = inWholeMilliseconds / MILLIS_PER_SECOND

    /** Media aritmética de duraciones, o `null` si la lista está vacía. */
    private fun List<Duration>.average(): Duration? =
        if (isEmpty()) null else (reduce(Duration::plus) / size)

    private companion object {
        const val MILLIS_PER_SECOND = 1000.0
    }
}
