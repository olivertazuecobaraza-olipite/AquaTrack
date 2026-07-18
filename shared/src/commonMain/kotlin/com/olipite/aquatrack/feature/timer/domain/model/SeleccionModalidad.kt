package com.olipite.aquatrack.feature.timer.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo

/**
 * Modalidad seleccionada a cronometrar (docs/03_timer §3): un [Estilo] concreto
 * (sin opción "Todos", spec §4) y una distancia en metros.
 */
data class SeleccionModalidad(
    val estilo: Estilo = Estilo.LIBRE,
    val distanciaMetros: Int = 100,
) {
    /** Nº de largos de la modalidad según la longitud de piscina dada. */
    fun largosObjetivo(poolLengthMeters: Int = DEFAULT_POOL_LENGTH_METERS): Int =
        distanciaMetros / poolLengthMeters
}

/**
 * Distancias de entrenamiento/competición soportadas (docs/03_timer §4, resuelto
 * 2026-07-08): todas múltiplo de 25 m. Se filtran por la longitud de piscina
 * real para no ofrecer nunca una distancia no múltiplo (spec §6).
 */
private val SUPPORTED_DISTANCES_METERS = listOf(25, 50, 100, 200, 400, 800, 1500)

fun distanciasDisponibles(poolLengthMeters: Int = DEFAULT_POOL_LENGTH_METERS): List<Int> =
    SUPPORTED_DISTANCES_METERS.filter { it % poolLengthMeters == 0 }
