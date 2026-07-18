package com.olipite.aquatrack.feature.team.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.core.common.runCatchingStorage
import com.olipite.aquatrack.core.database.AquaTrackDatabase
import com.olipite.aquatrack.feature.team.data.mapper.toColumnValue
import com.olipite.aquatrack.feature.team.data.mapper.toDomain
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementación local de [TeamRepository] sobre SQLDelight (rules.md §4.1:
 * equipos y nadadores son datos de dominio relacionales, no ajustes simples).
 */
internal class TeamRepositoryImpl(
    database: AquaTrackDatabase,
    private val dispatchers: DispatcherProvider,
) : TeamRepository {

    private val queries = database.teamQueries

    override fun observeTeam(teamId: String): Flow<Team?> =
        queries.selectTeamById(teamId)
            .asFlow()
            .mapToOneOrNull(dispatchers.io)
            .map { it?.toDomain() }

    override fun observeMembers(teamId: String): Flow<List<TeamMember>> =
        queries.selectMembersByTeam(teamId)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun createTeam(name: String, ownerUserId: String, ownerDisplayName: String): AppResult<Team> =
        runCatchingStorage {
            withContext(dispatchers.io) {
                val team = Team(
                    id = randomUuid(),
                    name = name,
                    inviteCode = generateInviteCode(),
                    ownerId = ownerUserId,
                )
                queries.insertTeam(
                    id = team.id,
                    name = team.name,
                    inviteCode = team.inviteCode,
                    ownerId = team.ownerId,
                )
                val ownerRoles = setOf(TeamRole.OWNER, TeamRole.COACH, TeamRole.SWIMMER)
                queries.insertMember(
                    id = ownerUserId,
                    teamId = team.id,
                    displayName = ownerDisplayName,
                    roles = ownerRoles.toColumnValue(),
                    showTimesToTeam = 1L,
                    appearInRanking = 1L,
                )
                team
            }
        }

    override suspend fun addMember(teamId: String, displayName: String): AppResult<TeamMember> =
        runCatchingStorage {
            withContext(dispatchers.io) {
                val member = TeamMember(
                    id = randomUuid(),
                    teamId = teamId,
                    displayName = displayName,
                    roles = setOf(TeamRole.SWIMMER),
                    showTimesToTeam = true,
                    appearInRanking = true,
                )
                queries.insertMember(
                    id = member.id,
                    teamId = member.teamId,
                    displayName = member.displayName,
                    roles = member.roles.toColumnValue(),
                    showTimesToTeam = if (member.showTimesToTeam) 1L else 0L,
                    appearInRanking = if (member.appearInRanking) 1L else 0L,
                )
                member
            }
        }

    /** Código de invitación legible, normalizado a mayúsculas (spec §3.1). */
    private fun generateInviteCode(): String =
        randomUuid().replace("-", "").take(INVITE_CODE_LENGTH).uppercase()

    private companion object {
        const val INVITE_CODE_LENGTH = 6
    }
}
