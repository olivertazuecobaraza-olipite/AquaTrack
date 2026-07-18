package com.olipite.aquatrack.feature.timer.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.timer_restart_confirm_cancel
import aquatrack.shared.generated.resources.timer_restart_confirm_discard
import aquatrack.shared.generated.resources.timer_restart_confirm_message
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Diálogo de confirmación de Reiniciar (ficha `comp_dialogo_confirmacion`,
 * decisión 2026-07-08, docs/03_timer §6): pregunta antes de descartar el
 * tiempo en curso. Sin rotación doodle (la ficha prioriza claridad en modales).
 */
@Composable
fun RestartConfirmationDialog(
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        shape = AquaTrackTheme.shapes.doodle,
        containerColor = AquaTrackTheme.colors.surface,
        text = {
            Text(
                text = stringResource(Res.string.timer_restart_confirm_message),
                color = AquaTrackTheme.colors.textPrimary,
            )
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.timer_restart_confirm_discard),
                variant = DoodleButtonVariant.DANGER,
                onClick = onConfirmar,
            )
        },
        dismissButton = {
            PrimaryButton(
                text = stringResource(Res.string.timer_restart_confirm_cancel),
                variant = DoodleButtonVariant.SECONDARY,
                onClick = onCancelar,
            )
        },
    )
}
