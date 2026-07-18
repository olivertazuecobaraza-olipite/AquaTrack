package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DomainError
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.profile.domain.repository.ProfileRepository
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * Resultado de [CreateTeam]: distingue el nombre inválido (validación local)
 * del fallo de persistencia, igual criterio que
 * [com.olipite.aquatrack.feature.profile.domain.usecase.UpdateProfileResult].
 */
sealed interface CreateTeamResult {
    data class Success(val team: Team) : CreateTeamResult
    data object InvalidName : CreateTeamResult
    data class PersistenceFailed(val error: DomainError) : CreateTeamResult
}

/**
 * Crea un equipo local con el usuario actual como owner (docs/04_team §2.1,
 * criterio §6.3: `roles == {OWNER, COACH, SWIMMER}`, `ownerId == user.id`).
 * Tras crear, fija `session.teamId` (spec §1, resolución de alcance: el
 * invitado gestiona su propio equipo).
 */
class CreateTeam(
    private val sessionRepository: SessionRepository,
    private val teamRepository: TeamRepository,
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(name: String): CreateTeamResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return CreateTeamResult.InvalidName

        val session = sessionRepository.observeSession().filterNotNull().first()
        val profile = profileRepository.observeProfile(session.userId).first()

        return when (val result = teamRepository.createTeam(trimmedName, session.userId, profile.fullName)) {
            is AppResult.Success -> {
                // El equipo ya se creó y persistió: si fijar el puntero en la sesión
                // fallara (mismo backend de settings, fallo muy improbable aquí), no
                // se pierden datos del equipo; se reportaría en un futuro reintento.
                sessionRepository.setTeamId(result.data.id)
                CreateTeamResult.Success(result.data)
            }
            is AppResult.Failure -> CreateTeamResult.PersistenceFailed(result.error)
        }
    }
}
