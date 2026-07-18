package com.olipite.aquatrack.feature.team.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo

/**
 * Filtro del ranking (docs/04_team §3.1, `MyTimesFilter`): modalidad concreta,
 * sin opción "Todos" — igual que el selector de modalidad de timer, el
 * ranking necesita una modalidad única para comparar tiempos entre sí.
 */
data class TeamFilter(
    val estilo: Estilo = Estilo.LIBRE,
    val distanciaMetros: Int = 100,
)
