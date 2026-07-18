package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository

/**
 * Resultado de [DeleteMemberMark]: distingue el borrado correcto del intento
 * sin permisos, mismo criterio que [CreateTeamResult].
 */
sealed interface DeleteMemberMarkResult {
    data object Success : DeleteMemberMarkResult
    data object NotAuthorized : DeleteMemberMarkResult
}

/**
 * Elimina la marca de un nadador del equipo, solo si [viewer] es owner o
 * entrenador (docs/04_team, borrado de marca de un nadador). Mismo criterio de
 * rol que [CanViewTimeRecordsUseCase] para el acceso elevado; a diferencia de
 * la vista, aquí NO basta con ser el propio nadador ni con `showTimesToTeam`:
 * el borrado es una acción destructiva reservada a quien gestiona el equipo.
 *
 * Reutiliza [TimesRepository] con `markId`, igual que [RecordMemberMark] lo
 * hace para anotar (mismo mecanismo de almacenamiento).
 */
class DeleteMemberMark(
    private val timesRepository: TimesRepository,
) {
    suspend operator fun invoke(viewer: TeamMember, markId: String): DeleteMemberMarkResult {
        if (TeamRole.OWNER !in viewer.roles && TeamRole.COACH !in viewer.roles) {
            return DeleteMemberMarkResult.NotAuthorized
        }
        timesRepository.eliminarMarca(markId)
        return DeleteMemberMarkResult.Success
    }
}
