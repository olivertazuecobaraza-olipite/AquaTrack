package com.olipite.aquatrack.feature.team.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.screen_team_subtitle
import aquatrack.shared.generated.resources.screen_team_title
import aquatrack.shared.generated.resources.team_add_member_action
import aquatrack.shared.generated.resources.team_add_member_action_emoji
import aquatrack.shared.generated.resources.team_error_emoji
import aquatrack.shared.generated.resources.team_error_message
import aquatrack.shared.generated.resources.team_error_retry
import aquatrack.shared.generated.resources.team_members_empty_emoji
import aquatrack.shared.generated.resources.team_members_empty_message
import aquatrack.shared.generated.resources.team_panel_subtitle
import aquatrack.shared.generated.resources.team_panel_title
import aquatrack.shared.generated.resources.team_ranking_empty_emoji
import aquatrack.shared.generated.resources.team_ranking_empty_message
import aquatrack.shared.generated.resources.team_title_emoji
import com.olipite.aquatrack.core.navigation.TAB_RESELECTED_KEY
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.DropdownOption
import com.olipite.aquatrack.core.ui.components.DropdownSelector
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.PageHeader
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.team.domain.model.RankingEntry
import com.olipite.aquatrack.feature.team.domain.model.TeamFilter
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamTab
import com.olipite.aquatrack.feature.team.presentation.components.AddMemberDialog
import com.olipite.aquatrack.feature.team.presentation.components.CreateTeamForm
import com.olipite.aquatrack.feature.team.presentation.components.MemberDetailView
import com.olipite.aquatrack.feature.team.presentation.components.MemberRow
import com.olipite.aquatrack.feature.team.presentation.components.RankingRow
import com.olipite.aquatrack.feature.team.presentation.components.RecordMarkDialog
import com.olipite.aquatrack.feature.team.presentation.components.TeamHeaderCard
import com.olipite.aquatrack.feature.team.presentation.components.TeamTabsRow
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.distanciasDisponibles
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Composable **stateful** (docs/04_team): resuelve el [TeamViewModel] vía
 * Koin y colecta su estado con ciclo de vida. Punto de entrada del grafo de
 * navegación para el destino `Team`.
 */
@Composable
fun TeamRoute(savedStateHandle: SavedStateHandle, modifier: Modifier = Modifier) {
    val viewModel: TeamViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val rankingListState = rememberLazyListState()
    val membersListState = rememberLazyListState()

    // Re-tap en la pestaña "Team" ya activa (AquaTrackScaffold.onSelect): vuelve al listado
    // (cierra el detalle de integrante si estaba abierto), refresca y sube el scroll arriba
    // del todo, en vez de navegar/animar una page nueva.
    val reselectCount by savedStateHandle.getStateFlow(TAB_RESELECTED_KEY, 0).collectAsStateWithLifecycle()
    LaunchedEffect(reselectCount) {
        if (reselectCount > 0) {
            viewModel.onCerrarDetalleIntegrante()
            viewModel.onRetry()
            rankingListState.animateScrollToItem(0)
            membersListState.animateScrollToItem(0)
        }
    }

    TeamScreen(
        state = state,
        rankingListState = rankingListState,
        membersListState = membersListState,
        onNewTeamNameChange = viewModel::onNewTeamNameChange,
        onCrearEquipo = viewModel::onCrearEquipo,
        onCambiarPestaña = viewModel::onCambiarPestaña,
        onCambiarFiltroEstilo = viewModel::onCambiarFiltroEstilo,
        onCambiarFiltroDistancia = viewModel::onCambiarFiltroDistancia,
        onMostrarFormularioAñadirIntegrante = viewModel::onMostrarFormularioAñadirIntegrante,
        onOcultarFormularioAñadirIntegrante = viewModel::onOcultarFormularioAñadirIntegrante,
        onNuevoIntegranteNombreChange = viewModel::onNuevoIntegranteNombreChange,
        onAñadirIntegrante = viewModel::onAñadirIntegrante,
        onSeleccionarIntegrante = viewModel::onSeleccionarIntegrante,
        onCerrarDetalleIntegrante = viewModel::onCerrarDetalleIntegrante,
        onMostrarFormularioAnotarTiempo = viewModel::onMostrarFormularioAnotarTiempo,
        onOcultarFormularioAnotarTiempo = viewModel::onOcultarFormularioAnotarTiempo,
        onAnotarTiempo = viewModel::onAnotarTiempo,
        onEliminarMarcaIntegrante = viewModel::onEliminarMarcaIntegrante,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

/**
 * Composable **stateless**: `when` exhaustivo sobre [TeamUiState].
 */
@Composable
fun TeamScreen(
    state: TeamUiState,
    rankingListState: LazyListState,
    membersListState: LazyListState,
    onNewTeamNameChange: (String) -> Unit,
    onCrearEquipo: () -> Unit,
    onCambiarPestaña: (TeamTab) -> Unit,
    onCambiarFiltroEstilo: (Estilo) -> Unit,
    onCambiarFiltroDistancia: (Int) -> Unit,
    onMostrarFormularioAñadirIntegrante: () -> Unit,
    onOcultarFormularioAñadirIntegrante: () -> Unit,
    onNuevoIntegranteNombreChange: (String) -> Unit,
    onAñadirIntegrante: () -> Unit,
    onSeleccionarIntegrante: (String) -> Unit,
    onCerrarDetalleIntegrante: () -> Unit,
    onMostrarFormularioAnotarTiempo: () -> Unit,
    onOcultarFormularioAnotarTiempo: () -> Unit,
    onAnotarTiempo: (Estilo, Int, Duration) -> Unit,
    onEliminarMarcaIntegrante: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is TeamUiState.Loading -> LoadingContent(modifier)
        is TeamUiState.NoTeam -> NoTeamContent(
            state = state,
            onNewTeamNameChange = onNewTeamNameChange,
            onCrearEquipo = onCrearEquipo,
            modifier = modifier,
        )
        is TeamUiState.Panel -> PanelContent(
            state = state,
            rankingListState = rankingListState,
            membersListState = membersListState,
            onCambiarPestaña = onCambiarPestaña,
            onCambiarFiltroEstilo = onCambiarFiltroEstilo,
            onCambiarFiltroDistancia = onCambiarFiltroDistancia,
            onMostrarFormularioAñadirIntegrante = onMostrarFormularioAñadirIntegrante,
            onOcultarFormularioAñadirIntegrante = onOcultarFormularioAñadirIntegrante,
            onNuevoIntegranteNombreChange = onNuevoIntegranteNombreChange,
            onAñadirIntegrante = onAñadirIntegrante,
            onSeleccionarIntegrante = onSeleccionarIntegrante,
            onCerrarDetalleIntegrante = onCerrarDetalleIntegrante,
            onMostrarFormularioAnotarTiempo = onMostrarFormularioAnotarTiempo,
            onOcultarFormularioAnotarTiempo = onOcultarFormularioAnotarTiempo,
            onAnotarTiempo = onAnotarTiempo,
            onEliminarMarcaIntegrante = onEliminarMarcaIntegrante,
            modifier = modifier,
        )
        is TeamUiState.Error -> ErrorContent(onRetry, modifier)
    }
}

@Composable
private fun NoTeamContent(
    state: TeamUiState.NoTeam,
    onNewTeamNameChange: (String) -> Unit,
    onCrearEquipo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        PageHeader(
            title = stringResource(Res.string.screen_team_title),
            emoji = stringResource(Res.string.team_title_emoji),
            subtitle = stringResource(Res.string.screen_team_subtitle),
        )
        CreateTeamForm(
            name = state.newTeamNameInput,
            onNameChange = onNewTeamNameChange,
            nameError = state.nameError,
            isCreating = state.isCreating,
            onCrear = onCrearEquipo,
        )
    }
}

@Composable
private fun PanelContent(
    state: TeamUiState.Panel,
    rankingListState: LazyListState,
    membersListState: LazyListState,
    onCambiarPestaña: (TeamTab) -> Unit,
    onCambiarFiltroEstilo: (Estilo) -> Unit,
    onCambiarFiltroDistancia: (Int) -> Unit,
    onMostrarFormularioAñadirIntegrante: () -> Unit,
    onOcultarFormularioAñadirIntegrante: () -> Unit,
    onNuevoIntegranteNombreChange: (String) -> Unit,
    onAñadirIntegrante: () -> Unit,
    onSeleccionarIntegrante: (String) -> Unit,
    onCerrarDetalleIntegrante: () -> Unit,
    onMostrarFormularioAnotarTiempo: () -> Unit,
    onOcultarFormularioAnotarTiempo: () -> Unit,
    onAnotarTiempo: (Estilo, Int, Duration) -> Unit,
    onEliminarMarcaIntegrante: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        if (state.selectedMember != null) {
            MemberDetailView(
                member = state.selectedMember,
                marks = state.selectedMemberMarks,
                canView = state.canViewSelectedMember,
                canDelete = state.canDeleteSelectedMemberMarks,
                onVolver = onCerrarDetalleIntegrante,
                onAnotarTiempo = onMostrarFormularioAnotarTiempo,
                onEliminarMarca = onEliminarMarcaIntegrante,
            )
        } else {
            PageHeader(
                title = stringResource(Res.string.team_panel_title),
                emoji = stringResource(Res.string.team_title_emoji),
                subtitle = stringResource(Res.string.team_panel_subtitle, state.team.name),
            )
            TeamHeaderCard(
                teamName = state.team.name,
                inviteCode = state.team.inviteCode,
                memberCount = state.members.size,
            )
            TeamTabsRow(activeTab = state.activeTab, onSelect = onCambiarPestaña)

            when (state.activeTab) {
                TeamTab.RANKING -> RankingTabContent(
                    ranking = state.ranking,
                    filter = state.filter,
                    listState = rankingListState,
                    onCambiarFiltroEstilo = onCambiarFiltroEstilo,
                    onCambiarFiltroDistancia = onCambiarFiltroDistancia,
                )
                TeamTab.MEMBERS -> MembersTabContent(
                    members = state.members,
                    ownerId = state.team.ownerId,
                    listState = membersListState,
                    onSeleccionarIntegrante = onSeleccionarIntegrante,
                    onAñadirIntegrante = onMostrarFormularioAñadirIntegrante,
                )
            }
        }
    }

    if (state.showAddMemberDialog) {
        AddMemberDialog(
            name = state.newMemberNameInput,
            onNameChange = onNuevoIntegranteNombreChange,
            onConfirmar = onAñadirIntegrante,
            onCancelar = onOcultarFormularioAñadirIntegrante,
        )
    }

    if (state.showRecordMarkDialog) {
        RecordMarkDialog(
            onConfirmar = { estilo, distanciaMetros, tiempoSegundos ->
                onAnotarTiempo(estilo, distanciaMetros, tiempoSegundos.seconds)
            },
            onCancelar = onOcultarFormularioAnotarTiempo,
        )
    }
}

@Composable
private fun RankingTabContent(
    ranking: List<RankingEntry>,
    filter: TeamFilter,
    listState: LazyListState,
    onCambiarFiltroEstilo: (Estilo) -> Unit,
    onCambiarFiltroDistancia: (Int) -> Unit,
) {
    val spacing = AquaTrackTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
        DropdownSelector(
            selected = DropdownOption(filter.estilo, estiloLabel(filter.estilo)),
            options = Estilo.entries.map { DropdownOption(it, estiloLabel(it)) },
            onSelect = onCambiarFiltroEstilo,
        )
        DropdownSelector(
            selected = DropdownOption(filter.distanciaMetros, "${filter.distanciaMetros} m"),
            options = distanciasDisponibles().map { DropdownOption(it, "$it m") },
            onSelect = onCambiarFiltroDistancia,
        )

        if (ranking.isEmpty()) {
            EmptyState(
                emoji = stringResource(Res.string.team_ranking_empty_emoji),
                message = stringResource(Res.string.team_ranking_empty_message),
            )
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = bottomNavBarContentPadding()),
                verticalArrangement = Arrangement.spacedBy(spacing.s2),
            ) {
                itemsIndexed(ranking, key = { _, entry -> entry.memberId }) { index, entry ->
                    RankingRow(position = index + 1, entry = entry)
                }
            }
        }
    }
}

@Composable
private fun MembersTabContent(
    members: List<TeamMember>,
    ownerId: String,
    listState: LazyListState,
    onSeleccionarIntegrante: (String) -> Unit,
    onAñadirIntegrante: () -> Unit,
) {
    val spacing = AquaTrackTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
        PrimaryButton(
            text = stringResource(Res.string.team_add_member_action),
            emoji = stringResource(Res.string.team_add_member_action_emoji),
            variant = DoodleButtonVariant.PRIMARY,
            onClick = onAñadirIntegrante,
        )

        if (members.size <= 1) {
            EmptyState(
                emoji = stringResource(Res.string.team_members_empty_emoji),
                message = stringResource(Res.string.team_members_empty_message),
            )
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = bottomNavBarContentPadding()),
                verticalArrangement = Arrangement.spacedBy(spacing.s2),
            ) {
                items(members, key = { it.id }) { member ->
                    MemberRow(
                        member = member,
                        isCurrentUser = member.id == ownerId,
                        onClick = { onSeleccionarIntegrante(member.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AquaTrackTheme.spacing.s4),
        verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s3),
    ) {
        EmptyState(
            emoji = stringResource(Res.string.team_error_emoji),
            message = stringResource(Res.string.team_error_message),
            action = {
                PrimaryButton(
                    text = stringResource(Res.string.team_error_retry),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = onRetry,
                )
            },
        )
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AquaTrackTheme.spacing.s3),
    ) {
        PageHeader(
            title = stringResource(Res.string.screen_team_title),
            emoji = stringResource(Res.string.team_title_emoji),
            subtitle = stringResource(Res.string.screen_team_subtitle),
        )
    }
}
