package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import kotlinx.coroutines.flow.Flow

/** Observa el roster de un equipo (punto de reutilización, mismo patrón que `ObserveMarcas`). */
class ObserveTeamMembers(
    private val teamRepository: TeamRepository,
) {
    operator fun invoke(teamId: String): Flow<List<TeamMember>> = teamRepository.observeMembers(teamId)
}
