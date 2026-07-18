package com.olipite.aquatrack.feature.timer.presentation

import com.olipite.aquatrack.feature.timer.domain.model.FaseCronometro
import com.olipite.aquatrack.feature.timer.domain.model.LargoParcial
import com.olipite.aquatrack.feature.timer.domain.model.SeleccionModalidad
import kotlin.time.Duration

/**
 * Estado de UI del cronómetro (docs/03_timer §3). A diferencia de my_times, no
 * modela `Empty`/`Error` a nivel de pantalla completa: la estructura (selector,
 * display, botones) es siempre renderizable, y la falta de referencia PB/promedio
 * es un dato ausente **inline** (campos nulos, spec §6 "no bloquea cronometrar"),
 * no un estado de pantalla distinto. Los fallos de referencia se degradan a `null`
 * en la capa `data` (nunca propagan como excepción), igual que la sesión invitado.
 */
sealed interface TimerUiState {

    /** Resolviendo la referencia de la modalidad por defecto al abrir la pestaña. */
    data object Loading : TimerUiState

    data class Content(
        val fase: FaseCronometro,
        val modalidad: SeleccionModalidad,
        val tiempoTotal: Duration,
        val tiempoLargoActual: Duration,
        val largos: List<LargoParcial>,
        val largosObjetivo: Int,
        val personalBest: Duration?,
        val promedioModalidad: Duration?,
        val puedeGuardar: Boolean,
        val showRestartConfirmation: Boolean = false,
        val savedConfirmationVisible: Boolean = false,
    ) : TimerUiState
}
