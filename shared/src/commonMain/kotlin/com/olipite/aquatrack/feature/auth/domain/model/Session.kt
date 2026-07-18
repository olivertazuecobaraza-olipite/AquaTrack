package com.olipite.aquatrack.feature.auth.domain.model

/**
 * Sesión local del usuario. Es la fuente del identificador ([userId]) que
 * consumen todas las páginas (times / stats / timer / team / profile).
 * Ver spec docs/00_auth §3.
 *
 * @property userId UUID v4 local, no vacío y estable entre reinicios.
 * @property isGuest hoy siempre `true` (no hay cuentas reales todavía).
 * @property teamId hoy siempre `null` para invitado; lo gestiona la feature team.
 */
data class Session(
    val userId: String,
    val isGuest: Boolean = true,
    val teamId: String? = null,
)
