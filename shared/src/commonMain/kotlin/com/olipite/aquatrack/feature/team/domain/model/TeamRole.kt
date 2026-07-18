package com.olipite.aquatrack.feature.team.domain.model

/**
 * Rol dentro de un equipo (docs/04_team §2.1). Una membresía puede tener
 * varios roles a la vez (`Set<TeamRole>`), p. ej. el creador del equipo
 * recibe `{OWNER, COACH, SWIMMER}` simultáneamente.
 */
enum class TeamRole { OWNER, COACH, SWIMMER }
