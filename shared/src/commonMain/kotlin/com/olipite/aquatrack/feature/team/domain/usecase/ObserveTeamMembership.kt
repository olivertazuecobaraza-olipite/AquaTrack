package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Resuelve el equipo de la sesión local vigente (docs/04_team §3, criterio
 * §6.1: sin `teamId` → `null`, con `teamId` → el equipo). Es la base de la
 * decisión "vista Unirse/Crear" vs. "panel de equipo".
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveTeamMembership(
    private val sessionRepository: SessionRepository,
    private val teamRepository: TeamRepository,
) {
    operator fun invoke(): Flow<Team?> =
        sessionRepository.observeSession()
            .filterNotNull()
            .flatMapLatest { session ->
                val teamId = session.teamId
                if (teamId == null) flowOf(null) else teamRepository.observeTeam(teamId)
            }
}
