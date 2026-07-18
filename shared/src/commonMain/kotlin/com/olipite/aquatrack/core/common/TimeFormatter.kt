package com.olipite.aquatrack.core.common

import kotlin.time.Duration

/**
 * Formato canónico de un tiempo de nado, reutilizado por times / stats / timer
 * (docs/01_my_times §4, criterio de aceptación §7.3). Lógica pura y sin estado.
 *
 * Reglas:
 * - `< 60 s`  → `SS.CCs`   (p. ej. `27.60s`)
 * - `≥ 60 s`  → `M:SS.CC`  (p. ej. `2:28.60`)
 *
 * Los segundos se muestran siempre con dos dígitos y las centésimas también.
 * La precisión es la centésima de segundo (las marcas se toman a ese detalle);
 * los milisegundos sobrantes se truncan. Una duración negativa se trata como 0.
 */
object TimeFormatter {

    private const val CENTIS_PER_SECOND = 100L
    private const val CENTIS_PER_MINUTE = 60L * CENTIS_PER_SECOND

    fun format(tiempo: Duration): String {
        val totalCentis = (tiempo.inWholeMilliseconds / 10).coerceAtLeast(0)

        val minutes = totalCentis / CENTIS_PER_MINUTE
        val seconds = (totalCentis % CENTIS_PER_MINUTE) / CENTIS_PER_SECOND
        val centis = totalCentis % CENTIS_PER_SECOND

        val ss = seconds.toString().padStart(2, '0')
        val cc = centis.toString().padStart(2, '0')

        return if (minutes == 0L) "$ss.${cc}s" else "$minutes:$ss.$cc"
    }
}
