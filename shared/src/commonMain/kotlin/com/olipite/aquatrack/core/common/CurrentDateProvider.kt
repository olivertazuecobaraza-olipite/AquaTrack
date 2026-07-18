package com.olipite.aquatrack.core.common

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/**
 * Provee la fecha actual de forma inyectable. Se usa en lugar de llamar a
 * `Clock.System` directamente para que los tests fijen "hoy" y sean
 * deterministas (mismo motivo que [DispatcherProvider]).
 *
 * Utilidad transversal de `core` porque la comparten varias features (times,
 * stats, timer).
 */
fun interface CurrentDateProvider {

    /** Fecha de hoy en la zona horaria del dispositivo. */
    fun today(): LocalDate
}

/**
 * Implementación real respaldada por el reloj del sistema (`kotlin.time.Clock`,
 * ya en la stdlib desde kotlinx-datetime 0.7.0) y la zona horaria del
 * dispositivo.
 */
class SystemCurrentDateProvider : CurrentDateProvider {
    override fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
}
