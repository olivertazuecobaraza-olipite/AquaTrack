package com.olipite.aquatrack.feature.team

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import com.olipite.aquatrack.feature.times.data.mapper.PersonalBestCalculator
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.model.ReferenciaModalidad
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration

/** Fake escrito a mano (stack.md §6) para los tests de `team`. */
internal class FakeTeamRepository(
    initialTeams: List<Team> = emptyList(),
    initialMembers: List<TeamMember> = emptyList(),
) : TeamRepository {
    private val teams = MutableStateFlow(initialTeams)
    private val members = MutableStateFlow(initialMembers)

    override fun observeTeam(teamId: String): Flow<Team?> =
        teams.map { list -> list.firstOrNull { it.id == teamId } }

    override fun observeMembers(teamId: String): Flow<List<TeamMember>> =
        members.map { list -> list.filter { it.teamId == teamId } }

    override suspend fun createTeam(name: String, ownerUserId: String, ownerDisplayName: String): AppResult<Team> {
        val team = Team(id = randomUuid(), name = name, inviteCode = "TEST01", ownerId = ownerUserId)
        teams.value = teams.value + team
        members.value = members.value + TeamMember(
            id = ownerUserId,
            teamId = team.id,
            displayName = ownerDisplayName,
            roles = setOf(TeamRole.OWNER, TeamRole.COACH, TeamRole.SWIMMER),
        )
        return AppResult.Success(team)
    }

    override suspend fun addMember(teamId: String, displayName: String): AppResult<TeamMember> {
        val member = TeamMember(id = randomUuid(), teamId = teamId, displayName = displayName, roles = setOf(TeamRole.SWIMMER))
        members.value = members.value + member
        return AppResult.Success(member)
    }
}

/**
 * [TimesRepository] fake **multi-usuario** real (a diferencia de
 * `feature.times.FakeTimesRepository`, que ignora `userId` y comparte un
 * único flujo): necesario porque `team` guarda marcas de varios `TeamMember`
 * bajo distintos `userId` (uno por integrante, ver `TeamMember.id`).
 */
internal class MultiUserFakeTimesRepository : TimesRepository {
    private val marcasPorUsuario = MutableStateFlow<Map<String, List<Marca>>>(emptyMap())

    override fun observeMarcas(userId: String): Flow<List<Marca>> =
        marcasPorUsuario.map { it[userId] ?: emptyList() }

    override suspend fun guardarMarca(userId: String, marca: Marca): Marca {
        val actualizadas = (marcasPorUsuario.value[userId] ?: emptyList()) + marca
        marcasPorUsuario.value = marcasPorUsuario.value + (userId to actualizadas)
        return PersonalBestCalculator.mark(actualizadas).first { it.id == marca.id }
    }

    override suspend fun getReferenciaModalidad(userId: String, estilo: Estilo, distanciaMetros: Int): ReferenciaModalidad {
        val tiempos = (marcasPorUsuario.value[userId] ?: emptyList())
            .filter { it.estilo == estilo && it.distanciaMetros == distanciaMetros }
            .map { it.tiempo }
        return if (tiempos.isEmpty()) {
            ReferenciaModalidad(personalBest = null, promedio = null)
        } else {
            ReferenciaModalidad(personalBest = tiempos.min(), promedio = tiempos.reduce(Duration::plus) / tiempos.size)
        }
    }

    override suspend fun eliminarMarca(id: String) {
        marcasPorUsuario.value = marcasPorUsuario.value.mapValues { (_, marcas) -> marcas.filterNot { it.id == id } }
    }

    fun seed(userId: String, marcas: List<Marca>) {
        marcasPorUsuario.value = marcasPorUsuario.value + (userId to marcas)
    }
}

internal fun teamMember(
    id: String,
    teamId: String = "team1",
    displayName: String = id,
    roles: Set<TeamRole> = setOf(TeamRole.SWIMMER),
    showTimesToTeam: Boolean = true,
    appearInRanking: Boolean = true,
) = TeamMember(id, teamId, displayName, roles, showTimesToTeam, appearInRanking)
