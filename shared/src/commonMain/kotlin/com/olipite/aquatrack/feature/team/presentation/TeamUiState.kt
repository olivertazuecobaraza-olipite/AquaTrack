package com.olipite.aquatrack.feature.team.presentation

import com.olipite.aquatrack.feature.team.domain.model.RankingEntry
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamFilter
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamTab
import com.olipite.aquatrack.feature.times.domain.model.Marca

/**
 * Estado de UI de Equipo (docs/04_team §3.1). Tres formas de alto nivel según
 * el criterio §6.1: sin `teamId` → [NoTeam] (formulario de creación); con
 * `teamId` → [Panel] (pestañas Ranking/Integrantes + detalle de integrante,
 * todo inline dentro del mismo estado, igual criterio que `TimerUiState`).
 */
sealed interface TeamUiState {

    data object Loading : TeamUiState

    data class NoTeam(
        val newTeamNameInput: String = "",
        val nameError: Boolean = false,
        val isCreating: Boolean = false,
    ) : TeamUiState

    data class Panel(
        val team: Team,
        val members: List<TeamMember>,
        val activeTab: TeamTab = TeamTab.RANKING,
        val filter: TeamFilter = TeamFilter(),
        val ranking: List<RankingEntry> = emptyList(),
        val showAddMemberDialog: Boolean = false,
        val newMemberNameInput: String = "",
        val selectedMember: TeamMember? = null,
        val selectedMemberMarks: List<Marca> = emptyList(),
        val canViewSelectedMember: Boolean = true,
        val canDeleteSelectedMemberMarks: Boolean = false,
        val showRecordMarkDialog: Boolean = false,
    ) : TeamUiState

    data object Error : TeamUiState
}
