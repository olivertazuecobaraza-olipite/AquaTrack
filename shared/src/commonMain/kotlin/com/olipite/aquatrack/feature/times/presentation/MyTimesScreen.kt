package com.olipite.aquatrack.feature.times.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_action_progress
import aquatrack.shared.generated.resources.my_times_action_progress_emoji
import aquatrack.shared.generated.resources.my_times_action_start
import aquatrack.shared.generated.resources.my_times_action_start_emoji
import aquatrack.shared.generated.resources.my_times_empty_emoji
import aquatrack.shared.generated.resources.my_times_empty_message
import aquatrack.shared.generated.resources.my_times_error_emoji
import aquatrack.shared.generated.resources.my_times_error_message
import aquatrack.shared.generated.resources.my_times_error_retry
import aquatrack.shared.generated.resources.my_times_kpi_best_emoji
import aquatrack.shared.generated.resources.my_times_kpi_best_label
import aquatrack.shared.generated.resources.my_times_kpi_best_subtitle
import aquatrack.shared.generated.resources.my_times_kpi_empty_value
import aquatrack.shared.generated.resources.my_times_kpi_sessions_emoji
import aquatrack.shared.generated.resources.my_times_kpi_sessions_label
import aquatrack.shared.generated.resources.my_times_kpi_sessions_subtitle
import aquatrack.shared.generated.resources.my_times_section_recent
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.navigation.TAB_RESELECTED_KEY
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.KpiCard
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.SwipeToDeleteCard
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.times.domain.model.KpiResumen
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.presentation.components.GreetingHeader
import com.olipite.aquatrack.feature.times.presentation.components.SectionHeader
import com.olipite.aquatrack.feature.times.presentation.components.SessionCard
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Composable **stateful** (docs/01_my_times): resuelve el [MyTimesViewModel] vía Koin, colecta su
 * estado con ciclo de vida y delega en el [MyTimesScreen] stateless. Punto de entrada usado por el
 * grafo de navegación.
 */
@Composable
fun MyTimesRoute(
    onIniciarSesion: () -> Unit,
    onVerProgreso: () -> Unit,
    onAbrirMarca: (String) -> Unit,
    savedStateHandle: SavedStateHandle,
    modifier: Modifier = Modifier,
) {
    val viewModel: MyTimesViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Re-tap en la pestaña "Times" ya activa (AquaTrackScaffold.onSelect): refresca y sube
    // el scroll arriba del todo en vez de navegar/animar una page nueva.
    val reselectCount by savedStateHandle.getStateFlow(TAB_RESELECTED_KEY, 0).collectAsStateWithLifecycle()
    LaunchedEffect(reselectCount) {
        if (reselectCount > 0) {
            viewModel.onRetry()
            listState.animateScrollToItem(0)
        }
    }

    MyTimesScreen(
        state = state,
        onIniciarSesion = onIniciarSesion,
        onVerProgreso = onVerProgreso,
        onAbrirMarca = onAbrirMarca,
        onEliminarMarca = viewModel::onEliminarMarca,
        onRetry = viewModel::onRetry,
        listState = listState,
        modifier = modifier,
    )
}

/**
 * Composable **stateless** (rules.md §3.2): recibe el estado ya resuelto y renderiza los cuatro
 * estados obligatorios de una pantalla con datos (`when` exhaustivo, sin `else`).
 */
@Composable
fun MyTimesScreen(
    state: MyTimesUiState,
    onIniciarSesion: () -> Unit,
    onVerProgreso: () -> Unit,
    onAbrirMarca: (String) -> Unit,
    onEliminarMarca: (String) -> Unit,
    onRetry: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
) {
    when (state) {
        is MyTimesUiState.Loading -> LoadingContent(modifier)
        is MyTimesUiState.Content -> ContentState(
            nombreUsuario = state.nombreUsuario,
            equipo = state.equipo,
            kpis = state.kpis,
            sesionesRecientes = state.sesionesRecientes,
            onIniciarSesion = onIniciarSesion,
            onVerProgreso = onVerProgreso,
            onAbrirMarca = onAbrirMarca,
            onEliminarMarca = onEliminarMarca,
            listState = listState,
            modifier = modifier,
        )
        is MyTimesUiState.Empty -> EmptyContentState(
            nombreUsuario = state.nombreUsuario,
            equipo = state.equipo,
            onIniciarSesion = onIniciarSesion,
            onVerProgreso = onVerProgreso,
            modifier = modifier,
        )
        is MyTimesUiState.Error -> ErrorContent(onRetry, modifier)
    }
}

@Composable
private fun ContentState(
    nombreUsuario: String,
    equipo: String?,
    kpis: KpiResumen,
    sesionesRecientes: List<Marca>,
    onIniciarSesion: () -> Unit,
    onVerProgreso: () -> Unit,
    onAbrirMarca: (String) -> Unit,
    onEliminarMarca: (String) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.s3,
            end = spacing.s3,
            top = spacing.s3,
            bottom = bottomNavBarContentPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        item { GreetingHeader(nombreUsuario, equipo) }
        item { KpiRow(kpis) }
        item { ActionRow(onIniciarSesion, onVerProgreso) }
        item { SectionHeader(stringResource(Res.string.my_times_section_recent)) }
        items(sesionesRecientes, key = { it.id }) { marca ->
            SwipeToDeleteCard(
                onDelete = { onEliminarMarca(marca.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                SessionCard(
                    marca = marca,
                    onClick = { onAbrirMarca(marca.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EmptyContentState(
    nombreUsuario: String,
    equipo: String?,
    onIniciarSesion: () -> Unit,
    onVerProgreso: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        GreetingHeader(nombreUsuario, equipo)
        KpiRow(kpis = KpiResumen(mejorTiempo = null, sesionesEsteMes = 0))
        ActionRow(onIniciarSesion, onVerProgreso)
        SectionHeader(stringResource(Res.string.my_times_section_recent))
        EmptyState(
            emoji = stringResource(Res.string.my_times_empty_emoji),
            message = stringResource(Res.string.my_times_empty_message),
            action = {
                PrimaryButton(
                    text = stringResource(Res.string.my_times_action_start),
                    emoji = stringResource(Res.string.my_times_action_start_emoji),
                    variant = DoodleButtonVariant.PRIMARY,
                    onClick = onIniciarSesion,
                )
            },
        )
    }
}

@Composable
private fun KpiRow(kpis: KpiResumen) {
    val spacing = AquaTrackTheme.spacing
    val mejor = kpis.mejorTiempo
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        modifier = Modifier.height(IntrinsicSize.Max),
    ) {
        KpiCard(
            emoji = stringResource(Res.string.my_times_kpi_best_emoji),
            label = stringResource(Res.string.my_times_kpi_best_label),
            value = mejor?.let { TimeFormatter.format(it.tiempo) }
                ?: stringResource(Res.string.my_times_kpi_empty_value),
            subtitle = mejor?.let {
                stringResource(Res.string.my_times_kpi_best_subtitle, it.distanciaMetros, estiloLabel(it.estilo))
            },
            valueColor = AquaTrackTheme.colors.accent,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        KpiCard(
            emoji = stringResource(Res.string.my_times_kpi_sessions_emoji),
            label = stringResource(Res.string.my_times_kpi_sessions_label),
            value = kpis.sesionesEsteMes.toString(),
            subtitle = stringResource(Res.string.my_times_kpi_sessions_subtitle),
            valueColor = AquaTrackTheme.colors.success,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

@Composable
private fun ActionRow(onIniciarSesion: () -> Unit, onVerProgreso: () -> Unit) {
    val spacing = AquaTrackTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        modifier = Modifier.height(IntrinsicSize.Max),
    ) {
        PrimaryButton(
            text = stringResource(Res.string.my_times_action_start),
            emoji = stringResource(Res.string.my_times_action_start_emoji),
            variant = DoodleButtonVariant.PRIMARY,
            onClick = onIniciarSesion,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        PrimaryButton(
            text = stringResource(Res.string.my_times_action_progress),
            emoji = stringResource(Res.string.my_times_action_progress_emoji),
            variant = DoodleButtonVariant.SECONDARY,
            onClick = onVerProgreso,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    // Skeleton mínimo: fondo papel con el saludo placeholder; sin KPIs ni lista a medias
    // (rules.md §3.5, estado Cargando).
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AquaTrackTheme.spacing.s3),
    ) {
        Text(
            text = "…",
            style = AquaTrackTheme.doodleType.pageTitle,
            color = AquaTrackTheme.colors.textSecondary,
        )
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
            emoji = stringResource(Res.string.my_times_error_emoji),
            message = stringResource(Res.string.my_times_error_message),
            action = {
                PrimaryButton(
                    text = stringResource(Res.string.my_times_error_retry),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = onRetry,
                )
            },
        )
    }
}
