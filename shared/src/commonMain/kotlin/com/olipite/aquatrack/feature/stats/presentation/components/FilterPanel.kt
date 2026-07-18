package com.olipite.aquatrack.feature.stats.presentation.components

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
import aquatrack.shared.generated.resources.stats_filter_distancia_emoji
import aquatrack.shared.generated.resources.stats_filter_distancia_label
import aquatrack.shared.generated.resources.stats_filter_estilo_emoji
import aquatrack.shared.generated.resources.stats_filter_estilo_label
import aquatrack.shared.generated.resources.stats_filter_todos
import aquatrack.shared.generated.resources.timer_distance_option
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
 * Panel de filtros (ficha `comp_panel_filtros`): card tintada cálida con dos
 * filas —Distancia y Estilo— separadas por línea discontinua. A diferencia de
 * `comp_selector_modalidad` (timer), aquí **sí** existe la opción "Todos"
 * (`null`, docs/02_my_stats §4): esto filtra datos, no configura una sesión.
 */
@Composable
fun FilterPanel(
    distanciaSeleccionada: Int?,
    estiloSeleccionado: Estilo?,
    distanciasDisponibles: List<Int>,
    onSeleccionarDistancia: (Int?) -> Unit,
    onSeleccionarEstilo: (Estilo?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodleAlt
    val todosLabel = stringResource(Res.string.stats_filter_todos)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltMedium)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.background, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        FilterRow(
            emoji = stringResource(Res.string.stats_filter_distancia_emoji),
            label = stringResource(Res.string.stats_filter_distancia_label),
        ) {
            DropdownSelector(
                selected = DropdownOption(
                    distanciaSeleccionada,
                    distanciaSeleccionada?.let { stringResource(Res.string.timer_distance_option, it) } ?: todosLabel,
                ),
                options = listOf(DropdownOption<Int?>(null, todosLabel)) +
                    distanciasDisponibles.map { DropdownOption(it, stringResource(Res.string.timer_distance_option, it)) },
                onSelect = onSeleccionarDistancia,
            )
        }
        DashedRowDivider()
        FilterRow(
            emoji = stringResource(Res.string.stats_filter_estilo_emoji),
            label = stringResource(Res.string.stats_filter_estilo_label),
        ) {
            DropdownSelector(
                selected = DropdownOption(estiloSeleccionado, estiloSeleccionado?.let { estiloLabel(it) } ?: todosLabel),
                options = listOf(DropdownOption<Estilo?>(null, todosLabel)) +
                    Estilo.entries.map { DropdownOption(it, estiloLabel(it)) },
                onSelect = onSeleccionarEstilo,
            )
        }
    }
}

@Composable
private fun FilterRow(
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
