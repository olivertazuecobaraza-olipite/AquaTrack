package com.olipite.aquatrack.feature.times.domain.model

/**
 * Resumen de indicadores (KPIs) del home de Mis Tiempos (docs/01_my_times §3).
 *
 * @property mejorTiempo Mejor marca del usuario (menor tiempo global) o `null`
 *   si aún no hay ninguna marca registrada; la UI muestra "—" en ese caso.
 * @property sesionesEsteMes Nº de marcas registradas en el mes en curso (≥ 0).
 */
data class KpiResumen(
    val mejorTiempo: Marca?,
    val sesionesEsteMes: Int,
)
