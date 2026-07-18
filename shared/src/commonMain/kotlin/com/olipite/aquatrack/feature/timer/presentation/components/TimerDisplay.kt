package com.olipite.aquatrack.feature.timer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_kpi_empty_value
import aquatrack.shared.generated.resources.timer_current_lap
import aquatrack.shared.generated.resources.timer_reference_pb
import aquatrack.shared.generated.resources.timer_reference_promedio
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

/**
 * Display del cronómetro (ficha `comp_display_cronometro`): card de solo
 * lectura con el tiempo total en grande y, debajo, "Largo actual" y la
 * referencia PB/promedio de la modalidad (decisión 2026-07-08, docs/03_timer
 * §4). Mismo estilo en CRONOMETRANDO y PAUSADO (la señal de pausa la da el
 * botón, no el display).
 */
@Composable
fun TimerDisplay(
    tiempoTotal: Duration,
    tiempoLargoActual: Duration,
    personalBest: Duration?,
    promedioModalidad: Duration?,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    val sinDato = stringResource(Res.string.my_times_kpi_empty_value)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltSmall)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s1),
    ) {
        Text(
            text = TimeFormatter.format(tiempoTotal),
            style = AquaTrackTheme.doodleType.handAccentLarge,
            color = AquaTrackTheme.colors.accent,
        )
        Text(
            text = stringResource(Res.string.timer_current_lap, TimeFormatter.format(tiempoLargoActual)),
            style = AquaTrackTheme.doodleType.handAccent,
            color = AquaTrackTheme.colors.textSecondary,
        )
        Text(
            text = stringResource(Res.string.timer_reference_pb, personalBest?.let(TimeFormatter::format) ?: sinDato),
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = AquaTrackTheme.colors.textSecondary,
        )
        Text(
            text = stringResource(
                Res.string.timer_reference_promedio,
                promedioModalidad?.let(TimeFormatter::format) ?: sinDato,
            ),
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = AquaTrackTheme.colors.textSecondary,
        )
    }
}
