package com.olipite.aquatrack.feature.team.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.team.domain.model.Team
import com.olipite.aquatrack.feature.team.domain.model.TeamFilter
import com.olipite.aquatrack.feature.team.domain.model.TeamTab
import com.olipite.aquatrack.feature.team.domain.usecase.AddTeamMember
import com.olipite.aquatrack.feature.team.domain.usecase.CanViewTimeRecordsUseCase
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.team.domain.usecase.CreateTeam
import com.olipite.aquatrack.feature.team.domain.usecase.CreateTeamResult
import com.olipite.aquatrack.feature.team.domain.usecase.DeleteMemberMark
import com.olipite.aquatrack.feature.team.domain.usecase.GetTeamRanking
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembers
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembership
import com.olipite.aquatrack.feature.team.domain.usecase.RecordMemberMark
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.usecase.ObserveMarcas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * ViewModel de Equipo (MVVM + UDF, rules.md §3.1). El estado combina la
 * membresía reactiva (`ObserveTeamMembership`) con el estado local de UI
 * (pestaña, filtro, formularios) y, cuando hay equipo, con el roster, el
 * ranking (recalculado al cambiar el filtro) y las marcas del integrante
 * inspeccionado — todo derivado con `combine`/`flatMapLatest`, nunca
 * mutaciones manuales de listas.
 *
 * `viewer` para [CanViewTimeRecordsUseCase] se resuelve como el integrante con
 * `id == team.ownerId`: válido en este alcance porque el único modo de tener
 * equipo es haberlo creado uno mismo (sin "unirse por código", docs/04_team
 * §1) — `session.userId == team.ownerId` siempre se cumple.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TeamViewModel(
    observeTeamMembership: ObserveTeamMembership,
    private val observeTeamMembers: ObserveTeamMembers,
    private val getTeamRanking: GetTeamRanking,
    private val observeMarcas: ObserveMarcas,
    private val createTeam: CreateTeam,
    private val addTeamMember: AddTeamMember,
    private val recordMemberMark: RecordMemberMark,
    private val canViewTimeRecords: CanViewTimeRecordsUseCase,
    private val deleteMemberMark: DeleteMemberMark,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private data class LocalState(
        val newTeamNameInput: String = "",
        val nameError: Boolean = false,
        val isCreating: Boolean = false,
        val activeTab: TeamTab = TeamTab.RANKING,
        val filter: TeamFilter = TeamFilter(),
        val showAddMemberDialog: Boolean = false,
        val newMemberNameInput: String = "",
        val selectedMemberId: String? = null,
        val showRecordMarkDialog: Boolean = false,
    )

    private val retryTrigger = MutableStateFlow(0)
    private val localState = MutableStateFlow(LocalState())

    val uiState: StateFlow<TeamUiState> = combine(
        retryTrigger.flatMapLatest { observeTeamMembership() },
        localState,
    ) { team, local -> team to local }
        .flatMapLatest { (team, local) -> contentFlow(team, local) }
        .catch { emit(TeamUiState.Error) }
        .flowOn(dispatchers.default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TeamUiState.Loading,
        )

    private fun contentFlow(team: Team?, local: LocalState) =
        if (team == null) {
            flowOf(
                TeamUiState.NoTeam(
                    newTeamNameInput = local.newTeamNameInput,
                    nameError = local.nameError,
                    isCreating = local.isCreating,
                ),
            )
        } else {
            panelFlow(team, local)
        }

    private fun panelFlow(team: Team, local: LocalState) = combine(
        observeTeamMembers(team.id),
        getTeamRanking(team.id, local.filter),
        local.selectedMemberId?.let(observeMarcas::invoke) ?: flowOf(emptyList()),
    ) { members, ranking, selectedMarks ->
        val viewer = members.firstOrNull { it.id == team.ownerId }
        val selectedMember = members.firstOrNull { it.id == local.selectedMemberId }
        val canView = when {
            selectedMember == null -> true
            viewer == null -> false
            else -> canViewTimeRecords(viewer, selectedMember)
        }
        val canDelete = viewer != null &&
            (TeamRole.OWNER in viewer.roles || TeamRole.COACH in viewer.roles)

        TeamUiState.Panel(
            team = team,
            members = members,
            activeTab = local.activeTab,
            filter = local.filter,
            ranking = ranking,
            showAddMemberDialog = local.showAddMemberDialog,
            newMemberNameInput = local.newMemberNameInput,
            selectedMember = selectedMember,
            selectedMemberMarks = if (canView) selectedMarks else emptyList(),
            canViewSelectedMember = canView,
            canDeleteSelectedMemberMarks = canDelete,
            showRecordMarkDialog = local.showRecordMarkDialog,
        )
    }

    fun onNewTeamNameChange(value: String) =
        localState.update { it.copy(newTeamNameInput = value, nameError = false) }

    fun onCrearEquipo() {
        val local = localState.value
        if (local.isCreating) return
        localState.update { it.copy(isCreating = true) }
        viewModelScope.launch(dispatchers.main) {
            when (createTeam(local.newTeamNameInput)) {
                is CreateTeamResult.Success -> localState.update {
                    it.copy(isCreating = false, newTeamNameInput = "", nameError = false)
                }
                is CreateTeamResult.InvalidName -> localState.update {
                    it.copy(isCreating = false, nameError = true)
                }
                is CreateTeamResult.PersistenceFailed -> localState.update { it.copy(isCreating = false) }
            }
        }
    }

    fun onCambiarPestaña(tab: TeamTab) = localState.update { it.copy(activeTab = tab) }

    fun onCambiarFiltroEstilo(estilo: Estilo) =
        localState.update { it.copy(filter = it.filter.copy(estilo = estilo)) }

    fun onCambiarFiltroDistancia(distanciaMetros: Int) =
        localState.update { it.copy(filter = it.filter.copy(distanciaMetros = distanciaMetros)) }

    fun onMostrarFormularioAñadirIntegrante() = localState.update { it.copy(showAddMemberDialog = true) }

    fun onOcultarFormularioAñadirIntegrante() =
        localState.update { it.copy(showAddMemberDialog = false, newMemberNameInput = "") }

    fun onNuevoIntegranteNombreChange(value: String) = localState.update { it.copy(newMemberNameInput = value) }

    fun onAñadirIntegrante() {
        val local = localState.value
        val teamId = (uiState.value as? TeamUiState.Panel)?.team?.id ?: return
        viewModelScope.launch(dispatchers.main) {
            val result = addTeamMember(teamId, local.newMemberNameInput)
            if (result is AppResult.Success) {
                localState.update { it.copy(showAddMemberDialog = false, newMemberNameInput = "") }
            }
        }
    }

    fun onSeleccionarIntegrante(memberId: String) = localState.update { it.copy(selectedMemberId = memberId) }

    fun onCerrarDetalleIntegrante() = localState.update { it.copy(selectedMemberId = null, showRecordMarkDialog = false) }

    fun onMostrarFormularioAnotarTiempo() = localState.update { it.copy(showRecordMarkDialog = true) }

    fun onOcultarFormularioAnotarTiempo() = localState.update { it.copy(showRecordMarkDialog = false) }

    fun onAnotarTiempo(estilo: Estilo, distanciaMetros: Int, tiempo: Duration) {
        val memberId = localState.value.selectedMemberId ?: return
        viewModelScope.launch(dispatchers.main) {
            recordMemberMark(memberId, estilo, distanciaMetros, tiempo)
            localState.update { it.copy(showRecordMarkDialog = false) }
        }
    }

    fun onRetry() {
        retryTrigger.value += 1
    }

    /**
     * Elimina la marca [markId] del integrante inspeccionado (swipe-to-delete,
     * tras confirmar), solo si el usuario actual tiene rol owner/entrenador —
     * comprobado de nuevo aquí (no solo en la UI) por [DeleteMemberMark]. No
     * hace falta actualizar `uiState` a mano: `selectedMemberMarks` viene de
     * `observeMarcas`, reactivo.
     */
    fun onEliminarMarcaIntegrante(markId: String) {
        val panel = uiState.value as? TeamUiState.Panel ?: return
        val viewer = panel.members.firstOrNull { it.id == panel.team.ownerId } ?: return
        viewModelScope.launch(dispatchers.main) {
            deleteMemberMark(viewer, markId)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
