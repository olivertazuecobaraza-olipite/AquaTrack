package com.olipite.aquatrack.feature.profile.domain.model

import com.olipite.aquatrack.feature.times.domain.model.Estilo
import kotlin.time.Duration

/**
 * Marca objetivo del nadador (docs/05_profile_settings §5.1): modalidad +
 * tiempo objetivo. Solo lectura en esta pantalla (spec §7.3: no existe ninguna
 * feature de creación de objetivos en el proyecto todavía, por lo que
 * [com.olipite.aquatrack.feature.profile.domain.repository.GoalsRepository]
 * siempre devuelve una lista vacía en este alcance).
 */
data class Goal(
    val estilo: Estilo,
    val distanciaMetros: Int,
    val targetTime: Duration,
)
