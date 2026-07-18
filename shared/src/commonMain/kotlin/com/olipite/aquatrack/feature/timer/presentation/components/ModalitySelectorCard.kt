package com.olipite.aquatrack.feature.timer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.timer_distance_option
import aquatrack.shared.generated.resources.timer_selector_distancia_emoji
import aquatrack.shared.generated.resources.timer_selector_distancia_label
import aquatrack.shared.generated.resources.timer_selector_estilo_emoji
import aquatrack.shared.generated.resources.timer_selector_estilo_label
import com.olipite.aquatrack.core.ui.components.DashedRowDivider
import com.olipite.aquatrack.core.ui.components.DropdownOption
import com.olipite.aquatrack.core.ui.components.DropdownSelector
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import org.jetbrains.compose.resources.stringResource

/**
 * Selector de modalidad (ficha `comp_selector_modalidad`): card tipo nota con
 * dos filas —Estilo y Distancia— separadas por una línea discontinua. Solo
 * visible en fase PREPARACIÓN (spec §4): no ofrece "Todos", exige una modalidad
 * concreta.
 */
@Composable
fun ModalitySelectorCard(
    estilo: Estilo,
    distanciaMetros: Int,
    distanciasDisponibles: List<Int>,
    onSeleccionarEstilo: (Estilo) -> Unit,
    onSeleccionarDistancia: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltSmall)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        ModalityRow(
            emoji = stringResource(Res.string.timer_selector_estilo_emoji),
            label = stringResource(Res.string.timer_selector_estilo_label),
        ) {
            DropdownSelector(
                selected = DropdownOption(estilo, estiloLabel(estilo)),
                options = Estilo.entries.map { DropdownOption(it, estiloLabel(it)) },
                onSelect = onSeleccionarEstilo,
            )
        }
        DashedRowDivider()
        ModalityRow(
            emoji = stringResource(Res.string.timer_selector_distancia_emoji),
            label = stringResource(Res.string.timer_selector_distancia_label),
        ) {
            DropdownSelector(
                selected = DropdownOption(
                    distanciaMetros,
                    stringResource(Res.string.timer_distance_option, distanciaMetros),
                ),
                options = distanciasDisponibles.map {
                    DropdownOption(it, stringResource(Res.string.timer_distance_option, it))
                },
                onSelect = onSeleccionarDistancia,
            )
        }
    }
}

@Composable
private fun ModalityRow(
    emoji: String,
    label: String,
    selector: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = emoji, style = AquaTrackTheme.doodleType.handAccent)
            Text(
                text = label,
                style = AquaTrackTheme.doodleType.handAccent,
                color = AquaTrackTheme.colors.ink,
            )
        }
        selector()
    }
}
