package com.olipite.aquatrack.feature.team.domain.model

/**
 * Equipo local (docs/04_team §2.1, modelo "papel y boli" — resolución de
 * alcance 2026-07-08). `inviteCode` se genera y se muestra (para compartir en
 * el futuro modo online) pero ningún flujo de esta fase lo consume: no existe
 * "unirse por código" sin backend.
 */
data class Team(
    val id: String,
    val name: String,
    val inviteCode: String,
    val ownerId: String,
)
