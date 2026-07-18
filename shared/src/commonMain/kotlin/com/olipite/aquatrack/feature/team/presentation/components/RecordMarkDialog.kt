package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_record_mark_cancel
import aquatrack.shared.generated.resources.team_record_mark_confirm
import aquatrack.shared.generated.resources.team_record_mark_distance_label
import aquatrack.shared.generated.resources.team_record_mark_style_label
import aquatrack.shared.generated.resources.team_record_mark_time_label
import aquatrack.shared.generated.resources.team_record_mark_time_placeholder
import aquatrack.shared.generated.resources.team_record_mark_title
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.DropdownOption
import com.olipite.aquatrack.core.ui.components.DropdownSelector
import com.olipite.aquatrack.core.ui.components.NotebookTextField
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.distanciasDisponibles
import org.jetbrains.compose.resources.stringResource

/**
 * Formulario de anotar tiempo (ficha `comp_formulario_anotar_tiempo`,
 * docs/04_team resolución de alcance): el owner/entrenador introduce a mano
 * la marca de un integrante sin cronómetro propio — reutiliza el mismo par
 * estilo/distancia que Fase 2 (timer).
 */
@Composable
fun RecordMarkDialog(
    onConfirmar: (estilo: Estilo, distanciaMetros: Int, tiempoSegundos: Double) -> Unit,
    onCancelar: () -> Unit,
) {
    var estilo by remember { mutableStateOf(Estilo.LIBRE) }
    val distancias = remember { distanciasDisponibles() }
    var distanciaMetros by remember { mutableStateOf(distancias.first()) }
    var tiempoTexto by remember { mutableStateOf("") }
    val tiempoSegundos = tiempoTexto.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onCancelar,
        shape = AquaTrackTheme.shapes.doodle,
        containerColor = AquaTrackTheme.colors.surface,
        title = { Text(text = stringResource(Res.string.team_record_mark_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s3)) {
                Text(
                    text = stringResource(Res.string.team_record_mark_style_label),
                    color = AquaTrackTheme.colors.textSecondary,
                )
                DropdownSelector(
                    selected = DropdownOption(estilo, estiloLabel(estilo)),
                    options = Estilo.entries.map { DropdownOption(it, estiloLabel(it)) },
                    onSelect = { estilo = it },
                )
                Text(
                    text = stringResource(Res.string.team_record_mark_distance_label),
                    color = AquaTrackTheme.colors.textSecondary,
                )
                DropdownSelector(
                    selected = DropdownOption(distanciaMetros, "$distanciaMetros m"),
                    options = distancias.map { DropdownOption(it, "$it m") },
                    onSelect = { distanciaMetros = it },
                )
                NotebookTextField(
                    value = tiempoTexto,
                    onValueChange = { tiempoTexto = it },
                    label = stringResource(Res.string.team_record_mark_time_label),
                    placeholder = stringResource(Res.string.team_record_mark_time_placeholder),
                    isError = tiempoTexto.isNotEmpty() && tiempoSegundos == null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.team_record_mark_confirm),
                variant = DoodleButtonVariant.PRIMARY,
                enabled = tiempoSegundos != null && tiempoSegundos > 0,
                onClick = { tiempoSegundos?.let { onConfirmar(estilo, distanciaMetros, it) } },
            )
        },
        dismissButton = {
            PrimaryButton(
                text = stringResource(Res.string.team_record_mark_cancel),
                variant = DoodleButtonVariant.SECONDARY,
                onClick = onCancelar,
            )
        },
    )
}
