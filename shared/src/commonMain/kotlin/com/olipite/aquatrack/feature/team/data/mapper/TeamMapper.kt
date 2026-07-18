package com.olipite.aquatrack.feature.team.data.mapper

import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.team.TeamEntity
import com.olipite.aquatrack.team.TeamMemberEntity

/** Mapeo fila SQLDelight ↔ dominio (frontera `data`, rules.md §4.2). */
internal fun TeamEntity.toDomain(): Team = Team(
    id = id,
    name = name,
    inviteCode = inviteCode,
    ownerId = ownerId,
)

internal fun TeamMemberEntity.toDomain(): TeamMember = TeamMember(
    id = id,
    teamId = teamId,
    displayName = displayName,
    roles = roles.split(ROLE_SEPARATOR).filter { it.isNotEmpty() }.map { TeamRole.valueOf(it) }.toSet(),
    showTimesToTeam = showTimesToTeam == 1L,
    appearInRanking = appearInRanking == 1L,
)

/** `Set<TeamRole>` → texto separado por comas para la columna `roles`. */
internal fun Set<TeamRole>.toColumnValue(): String = joinToString(ROLE_SEPARATOR) { it.name }

private const val ROLE_SEPARATOR = ","
