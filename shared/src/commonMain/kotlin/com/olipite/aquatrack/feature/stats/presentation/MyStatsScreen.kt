package com.olipite.aquatrack.feature.stats.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_kpi_empty_value
import aquatrack.shared.generated.resources.screen_stats_subtitle
import aquatrack.shared.generated.resources.screen_stats_title
import aquatrack.shared.generated.resources.stats_empty_emoji
import aquatrack.shared.generated.resources.stats_empty_message
import aquatrack.shared.generated.resources.stats_error_emoji
import aquatrack.shared.generated.resources.stats_error_message
import aquatrack.shared.generated.resources.stats_error_retry
import aquatrack.shared.generated.resources.stats_kpi_average_emoji
import aquatrack.shared.generated.resources.stats_kpi_average_label
import aquatrack.shared.generated.resources.stats_kpi_best_emoji
import aquatrack.shared.generated.resources.stats_kpi_best_label
import aquatrack.shared.generated.resources.stats_title_emoji
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.navigation.TAB_RESELECTED_KEY
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.KpiCard
import com.olipite.aquatrack.core.ui.components.PageHeader
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.stats.domain.model.ResumenEstadisticas
import com.olipite.aquatrack.feature.stats.presentation.components.EvolutionChart
import com.olipite.aquatrack.feature.stats.presentation.components.FilterPanel
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Composable **stateful** (docs/02_my_stats): resuelve el [MyStatsViewModel]
 * vía Koin y colecta su estado con ciclo de vida. Punto de entrada del grafo
 * de navegación para el destino `Stats`.
 */
@Composable
fun MyStatsRoute(savedStateHandle: SavedStateHandle, modifier: Modifier = Modifier) {
    val viewModel: MyStatsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Re-tap en la pestaña "Stats" ya activa (AquaTrackScaffold.onSelect): refresca y sube
    // el scroll arriba del todo en vez de navegar/animar una page nueva.
    val reselectCount by savedStateHandle.getStateFlow(TAB_RESELECTED_KEY, 0).collectAsStateWithLifecycle()
    LaunchedEffect(reselectCount) {
        if (reselectCount > 0) {
            viewModel.onRetry()
            scrollState.animateScrollTo(0)
        }
    }

    MyStatsScreen(
        state = state,
        onCambiarFiltroDistancia = viewModel::onCambiarFiltroDistancia,
        onCambiarFiltroEstilo = viewModel::onCambiarFiltroEstilo,
        onRetry = viewModel::onRetry,
        scrollState = scrollState,
        modifier = modifier,
    )
}

/**
 * Composable **stateless**: `when` exhaustivo sobre [MyStatsUiState].
 */
@Composable
fun MyStatsScreen(
    state: MyStatsUiState,
    onCambiarFiltroDistancia: (Int?) -> Unit,
    onCambiarFiltroEstilo: (Estilo?) -> Unit,
    onRetry: () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
) {
    when (state) {
        is MyStatsUiState.Loading -> LoadingContent(modifier)
        is MyStatsUiState.Content -> ContentState(
            state = state,
            onCambiarFiltroDistancia = onCambiarFiltroDistancia,
            onCambiarFiltroEstilo = onCambiarFiltroEstilo,
            scrollState = scrollState,
            modifier = modifier,
        )
        is MyStatsUiState.Empty -> EmptyContent(modifier)
        is MyStatsUiState.Error -> ErrorContent(onRetry, modifier)
    }
}

@Composable
private fun ContentState(
    state: MyStatsUiState.Content,
    onCambiarFiltroDistancia: (Int?) -> Unit,
    onCambiarFiltroEstilo: (Estilo?) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                start = spacing.s3,
                end = spacing.s3,
                top = spacing.s3,
                bottom = bottomNavBarContentPadding(),
            ),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        PageHeader(
            title = stringResource(Res.string.screen_stats_title),
            emoji = stringResource(Res.string.stats_title_emoji),
            subtitle = stringResource(Res.string.screen_stats_subtitle),
        )
        FilterPanel(
            distanciaSeleccionada = state.filtro.distanciaMetros,
            estiloSeleccionado = state.filtro.estilo,
            distanciasDisponibles = state.distanciasDisponibles,
            onSeleccionarDistancia = onCambiarFiltroDistancia,
            onSeleccionarEstilo = onCambiarFiltroEstilo,
        )
        EvolutionChart(serie = state.serie)
        KpiRow(state.resumen)
    }
}

@Composable
private fun KpiRow(resumen: ResumenEstadisticas) {
    val spacing = AquaTrackTheme.spacing
    val sinDato = stringResource(Res.string.my_times_kpi_empty_value)
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s2)) {
        KpiCard(
            emoji = stringResource(Res.string.stats_kpi_best_emoji),
            label = stringResource(Res.string.stats_kpi_best_label),
            value = resumen.mejorTiempo?.let(TimeFormatter::format) ?: sinDato,
            valueColor = AquaTrackTheme.colors.success,
            modifier = Modifier.weight(1f),
        )
        KpiCard(
            emoji = stringResource(Res.string.stats_kpi_average_emoji),
            label = stringResource(Res.string.stats_kpi_average_label),
            value = resumen.promedio?.let(TimeFormatter::format) ?: sinDato,
            valueColor = AquaTrackTheme.colors.accent,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    val spacing = AquaTrackTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        PageHeader(
            title = stringResource(Res.string.screen_stats_title),
            emoji = stringResource(Res.string.stats_title_emoji),
            subtitle = stringResource(Res.string.screen_stats_subtitle),
        )
        EmptyState(
            emoji = stringResource(Res.string.stats_empty_emoji),
            message = stringResource(Res.string.stats_empty_message),
            modifier = Modifier.fillMaxWidth(),
        )
        KpiRow(ResumenEstadisticas(mejorTiempo = null, promedio = null))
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
            title = stringResource(Res.string.screen_stats_title),
            emoji = stringResource(Res.string.stats_title_emoji),
            subtitle = stringResource(Res.string.screen_stats_subtitle),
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
            emoji = stringResource(Res.string.stats_error_emoji),
            message = stringResource(Res.string.stats_error_message),
            action = {
                PrimaryButton(
                    text = stringResource(Res.string.stats_error_retry),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = onRetry,
                )
            },
        )
    }
}
