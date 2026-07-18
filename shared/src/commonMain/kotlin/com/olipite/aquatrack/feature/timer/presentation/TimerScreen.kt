package com.olipite.aquatrack.feature.timer.presentation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.timer_action_lap
import aquatrack.shared.generated.resources.timer_action_lap_emoji
import aquatrack.shared.generated.resources.timer_action_pause
import aquatrack.shared.generated.resources.timer_action_pause_emoji
import aquatrack.shared.generated.resources.timer_action_ready
import aquatrack.shared.generated.resources.timer_action_ready_emoji
import aquatrack.shared.generated.resources.timer_action_resume
import aquatrack.shared.generated.resources.timer_action_resume_emoji
import aquatrack.shared.generated.resources.timer_action_restart
import aquatrack.shared.generated.resources.timer_action_restart_emoji
import aquatrack.shared.generated.resources.timer_action_save
import aquatrack.shared.generated.resources.timer_action_save_emoji
import aquatrack.shared.generated.resources.timer_action_start
import aquatrack.shared.generated.resources.timer_action_start_emoji
import aquatrack.shared.generated.resources.timer_subtitle_cronometrando
import aquatrack.shared.generated.resources.timer_subtitle_listo
import aquatrack.shared.generated.resources.screen_timer_subtitle
import aquatrack.shared.generated.resources.timer_title_emoji
import aquatrack.shared.generated.resources.screen_timer_title
import com.olipite.aquatrack.core.navigation.TAB_RESELECTED_KEY
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.PageHeader
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.FaseCronometro
import com.olipite.aquatrack.feature.timer.domain.model.distanciasDisponibles
import com.olipite.aquatrack.feature.timer.presentation.components.ModalityChip
import com.olipite.aquatrack.feature.timer.presentation.components.ModalitySelectorCard
import com.olipite.aquatrack.feature.timer.presentation.components.RestartConfirmationDialog
import com.olipite.aquatrack.feature.timer.presentation.components.SavedConfirmationBanner
import com.olipite.aquatrack.feature.timer.presentation.components.TimerDisplay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Composable **stateful** (docs/03_timer): resuelve el [TimerViewModel] vía
 * Koin y colecta su estado con ciclo de vida. Punto de entrada del grafo de
 * navegación para el destino `Timer`.
 */
@Composable
fun TimerRoute(savedStateHandle: SavedStateHandle, modifier: Modifier = Modifier) {
    val viewModel: TimerViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Re-tap en la pestaña "Timer" ya activa (AquaTrackScaffold.onSelect): solo sube el
    // scroll arriba del todo. A diferencia de las demás pages, NO se refrescan datos aquí
    // (no hay un `onRetry` de repositorio, y forzar una recarga podría interferir con un
    // cronometraje en curso si el usuario re-toca el icono sin querer mientras nada).
    val reselectCount by savedStateHandle.getStateFlow(TAB_RESELECTED_KEY, 0).collectAsStateWithLifecycle()
    LaunchedEffect(reselectCount) {
        if (reselectCount > 0) {
            scrollState.animateScrollTo(0)
        }
    }

    TimerScreen(
        state = state,
        onSeleccionarEstilo = viewModel::onSeleccionarEstilo,
        onSeleccionarDistancia = viewModel::onSeleccionarDistancia,
        onListoParaNadar = viewModel::onListoParaNadar,
        onIniciarCronometro = viewModel::onIniciarCronometro,
        onRegistrarLargo = viewModel::onRegistrarLargo,
        onPausar = viewModel::onPausar,
        onReanudar = viewModel::onReanudar,
        onGuardar = viewModel::onGuardar,
        onReiniciarRequested = viewModel::onReiniciarRequested,
        onConfirmarReiniciar = viewModel::onConfirmarReiniciar,
        onCancelarReiniciar = viewModel::onCancelarReiniciar,
        scrollState = scrollState,
        modifier = modifier,
    )
}

/**
 * Composable **stateless**: `when` exhaustivo sobre [TimerUiState]. No hay
 * `Empty`/`Error` de pantalla completa (ver [TimerUiState], razonamiento).
 */
@Composable
fun TimerScreen(
    state: TimerUiState,
    onSeleccionarEstilo: (Estilo) -> Unit,
    onSeleccionarDistancia: (Int) -> Unit,
    onListoParaNadar: () -> Unit,
    onIniciarCronometro: () -> Unit,
    onRegistrarLargo: () -> Unit,
    onPausar: () -> Unit,
    onReanudar: () -> Unit,
    onGuardar: () -> Unit,
    onReiniciarRequested: () -> Unit,
    onConfirmarReiniciar: () -> Unit,
    onCancelarReiniciar: () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
) {
    when (state) {
        is TimerUiState.Loading -> LoadingContent(modifier)
        is TimerUiState.Content -> ContentState(
            state = state,
            onSeleccionarEstilo = onSeleccionarEstilo,
            onSeleccionarDistancia = onSeleccionarDistancia,
            onListoParaNadar = onListoParaNadar,
            onIniciarCronometro = onIniciarCronometro,
            onRegistrarLargo = onRegistrarLargo,
            onPausar = onPausar,
            onReanudar = onReanudar,
            onGuardar = onGuardar,
            onReiniciarRequested = onReiniciarRequested,
            onConfirmarReiniciar = onConfirmarReiniciar,
            onCancelarReiniciar = onCancelarReiniciar,
            scrollState = scrollState,
            modifier = modifier,
        )
    }
}

@Composable
private fun ContentState(
    state: TimerUiState.Content,
    onSeleccionarEstilo: (Estilo) -> Unit,
    onSeleccionarDistancia: (Int) -> Unit,
    onListoParaNadar: () -> Unit,
    onIniciarCronometro: () -> Unit,
    onRegistrarLargo: () -> Unit,
    onPausar: () -> Unit,
    onReanudar: () -> Unit,
    onGuardar: () -> Unit,
    onReiniciarRequested: () -> Unit,
    onConfirmarReiniciar: () -> Unit,
    onCancelarReiniciar: () -> Unit,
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
            title = stringResource(Res.string.screen_timer_title),
            emoji = stringResource(Res.string.timer_title_emoji),
            subtitle = stringResource(
                when (state.fase) {
                    FaseCronometro.PREPARACION -> Res.string.screen_timer_subtitle
                    FaseCronometro.LISTO -> Res.string.timer_subtitle_listo
                    FaseCronometro.CRONOMETRANDO, FaseCronometro.PAUSADO -> Res.string.timer_subtitle_cronometrando
                },
            ),
        )

        if (state.savedConfirmationVisible) {
            SavedConfirmationBanner(modifier = Modifier.fillMaxWidth())
        }

        when (state.fase) {
            FaseCronometro.PREPARACION -> PreparacionContent(
                estilo = state.modalidad.estilo,
                distanciaMetros = state.modalidad.distanciaMetros,
                onSeleccionarEstilo = onSeleccionarEstilo,
                onSeleccionarDistancia = onSeleccionarDistancia,
                onListoParaNadar = onListoParaNadar,
            )
            FaseCronometro.LISTO -> ListoContent(
                state = state,
                onIniciarCronometro = onIniciarCronometro,
            )
            FaseCronometro.CRONOMETRANDO, FaseCronometro.PAUSADO -> CronometrandoContent(
                state = state,
                onRegistrarLargo = onRegistrarLargo,
                onPausar = onPausar,
                onReanudar = onReanudar,
                onGuardar = onGuardar,
                onReiniciarRequested = onReiniciarRequested,
            )
        }
    }

    if (state.showRestartConfirmation) {
        RestartConfirmationDialog(onConfirmar = onConfirmarReiniciar, onCancelar = onCancelarReiniciar)
    }
}

@Composable
private fun PreparacionContent(
    estilo: Estilo,
    distanciaMetros: Int,
    onSeleccionarEstilo: (Estilo) -> Unit,
    onSeleccionarDistancia: (Int) -> Unit,
    onListoParaNadar: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s3)) {
        ModalitySelectorCard(
            estilo = estilo,
            distanciaMetros = distanciaMetros,
            distanciasDisponibles = distanciasDisponibles(),
            onSeleccionarEstilo = onSeleccionarEstilo,
            onSeleccionarDistancia = onSeleccionarDistancia,
        )
        PrimaryButton(
            text = stringResource(Res.string.timer_action_ready),
            emoji = stringResource(Res.string.timer_action_ready_emoji),
            variant = DoodleButtonVariant.SUCCESS,
            onClick = onListoParaNadar,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Fase LISTO: cronómetro visible en `00:00`, parado — hace falta un toque explícito en
 * "Iniciar" para que empiece a correr (a diferencia de "Listo para nadar", que solo prepara
 * la pantalla).
 */
@Composable
private fun ListoContent(
    state: TimerUiState.Content,
    onIniciarCronometro: () -> Unit,
) {
    val spacing = AquaTrackTheme.spacing
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        ModalityChip(estilo = state.modalidad.estilo, distanciaMetros = state.modalidad.distanciaMetros)
        TimerDisplay(
            tiempoTotal = state.tiempoTotal,
            tiempoLargoActual = state.tiempoLargoActual,
            personalBest = state.personalBest,
            promedioModalidad = state.promedioModalidad,
        )
        PrimaryButton(
            text = stringResource(Res.string.timer_action_start),
            emoji = stringResource(Res.string.timer_action_start_emoji),
            variant = DoodleButtonVariant.SUCCESS,
            onClick = onIniciarCronometro,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CronometrandoContent(
    state: TimerUiState.Content,
    onRegistrarLargo: () -> Unit,
    onPausar: () -> Unit,
    onReanudar: () -> Unit,
    onGuardar: () -> Unit,
    onReiniciarRequested: () -> Unit,
) {
    val spacing = AquaTrackTheme.spacing
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        ModalityChip(estilo = state.modalidad.estilo, distanciaMetros = state.modalidad.distanciaMetros)
        TimerDisplay(
            tiempoTotal = state.tiempoTotal,
            tiempoLargoActual = state.tiempoLargoActual,
            personalBest = state.personalBest,
            promedioModalidad = state.promedioModalidad,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s2)) {
            if (state.fase == FaseCronometro.CRONOMETRANDO) {
                PrimaryButton(
                    text = stringResource(Res.string.timer_action_pause),
                    emoji = stringResource(Res.string.timer_action_pause_emoji),
                    variant = DoodleButtonVariant.SECONDARY,
                    onClick = onPausar,
                    modifier = Modifier.weight(1f),
                )
            } else {
                PrimaryButton(
                    text = stringResource(Res.string.timer_action_resume),
                    emoji = stringResource(Res.string.timer_action_resume_emoji),
                    variant = DoodleButtonVariant.SECONDARY,
                    onClick = onReanudar,
                    modifier = Modifier.weight(1f),
                )
            }
            PrimaryButton(
                text = stringResource(Res.string.timer_action_lap),
                emoji = stringResource(Res.string.timer_action_lap_emoji),
                variant = DoodleButtonVariant.PURPLE,
                onClick = onRegistrarLargo,
                enabled = state.fase == FaseCronometro.CRONOMETRANDO,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s2)) {
            PrimaryButton(
                text = stringResource(Res.string.timer_action_save),
                emoji = stringResource(Res.string.timer_action_save_emoji),
                variant = DoodleButtonVariant.SUCCESS,
                onClick = onGuardar,
                enabled = state.puedeGuardar,
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(
                text = stringResource(Res.string.timer_action_restart),
                emoji = stringResource(Res.string.timer_action_restart_emoji),
                variant = DoodleButtonVariant.DANGER,
                onClick = onReiniciarRequested,
                modifier = Modifier.weight(1f),
            )
        }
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
            title = stringResource(Res.string.screen_timer_title),
            emoji = stringResource(Res.string.timer_title_emoji),
            subtitle = stringResource(Res.string.screen_timer_subtitle),
        )
    }
}
