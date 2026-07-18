package com.olipite.aquatrack.feature.times.domain.model

/**
 * Modelo de dominio del dashboard de Mis Tiempos: agrega en una sola lectura los
 * datos que la pantalla necesita (docs/01_my_times §5, contrato
 * `getMyTimesDashboard`). La capa de presentación lo traduce a su `UiState`.
 *
 * @property nombreUsuario Nombre a saludar. Hoy es un placeholder para el
 *   invitado; lo sustituirá el perfil real en la Fase 4 (no hay cuentas todavía).
 * @property equipo Nombre del equipo o `null` si no tiene (caso invitado). Hoy
 *   siempre `null`: la resolución de equipo llega con la feature team (Fase 5).
 * @property kpis Indicadores resumidos (mejor tiempo + sesiones del mes).
 * @property sesionesRecientes Marcas más recientes, ya ordenadas por fecha desc.
 */
data class MyTimesDashboard(
    val nombreUsuario: String,
    val equipo: String?,
    val kpis: KpiResumen,
    val sesionesRecientes: List<Marca>,
)
