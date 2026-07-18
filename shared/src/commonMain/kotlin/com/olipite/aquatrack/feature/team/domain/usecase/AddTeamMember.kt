package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DomainError
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository

/**
 * Añade un nadador local al roster del equipo (docs/04_team §2.1, resolución
 * de alcance: registro sin cuenta real, solo nombre).
 */
class AddTeamMember(
    private val teamRepository: TeamRepository,
) {
    suspend operator fun invoke(teamId: String, displayName: String): AppResult<TeamMember> {
        val trimmed = displayName.trim()
        if (trimmed.isEmpty()) {
            return AppResult.Failure(DomainError.Validation("Nombre vacío"))
        }
        return teamRepository.addMember(teamId, trimmed)
    }
}
