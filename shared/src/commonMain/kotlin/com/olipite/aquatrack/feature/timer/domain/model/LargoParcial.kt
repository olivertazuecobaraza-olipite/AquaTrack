package com.olipite.aquatrack.feature.timer.domain.model

import kotlin.time.Duration

/** Un largo cronometrado dentro de la sesión en curso (docs/03_timer §3). */
data class LargoParcial(
    val indice: Int,
    val tiempo: Duration,
)
