package com.olipite.aquatrack.feature.team.domain.model

/**
 * Integrante de un equipo local (docs/04_team §2.1, resolución de alcance
 * 2026-07-08): un registro del roster, **sin cuenta real** salvo el propio
 * owner.
 *
 * @property id Para el owner, coincide con su `userId` de sesión (Fase 0);
 *   para el resto del roster, un UUID local generado al añadirlo. En ambos
 *   casos actúa como la clave `userId` bajo la que
 *   [com.olipite.aquatrack.feature.times.domain.repository.TimesRepository]
 *   guarda sus marcas — se reutiliza esa infraestructura en vez de crear un
 *   almacén de marcas paralelo (ver nota de arquitectura en `docs/04_team`).
 * @property showTimesToTeam Ajuste de privacidad del integrante (spec §2.2);
 *   lo controla el owner al gestionarlo, ya que no son cuentas reales con sus
 *   propios ajustes.
 * @property appearInRanking Criterio de inclusión en el ranking (spec §2.3).
 */
data class TeamMember(
    val id: String,
    val teamId: String,
    val displayName: String,
    val roles: Set<TeamRole>,
    val showTimesToTeam: Boolean = true,
    val appearInRanking: Boolean = true,
)
