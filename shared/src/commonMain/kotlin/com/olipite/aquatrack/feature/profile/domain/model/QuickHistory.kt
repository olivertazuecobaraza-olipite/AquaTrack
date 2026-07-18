package com.olipite.aquatrack.feature.profile.domain.model

import kotlin.time.Duration

/**
 * Resumen de historial rápido (docs/05_profile_settings §6): sesiones
 * registradas, mejor marca global y nº de estilos distintos practicados.
 *
 * Deviación menor de la spec: `bestTime` se modela como `Duration?` (no
 * `String?`) para mantener el tiempo sin formatear en dominio y formatearlo en
 * la UI con [com.olipite.aquatrack.core.common.TimeFormatter], igual que el
 * resto de features (times/timer/stats). `null` en cualquier campo numérico
 * con cero sesiones se representa como el propio `0`/`null`, no como ausencia
 * de objeto: la UI decide el "—".
 */
data class QuickHistory(
    val sessions: Int,
    val bestTime: Duration?,
    val strokes: Int,
)
