package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_add_member_cancel
import aquatrack.shared.generated.resources.team_add_member_confirm
import aquatrack.shared.generated.resources.team_add_member_name_label
import aquatrack.shared.generated.resources.team_add_member_name_placeholder
import aquatrack.shared.generated.resources.team_add_member_title
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.NotebookTextField
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Diálogo para añadir un nadador al roster local (ficha `comp_formulario_codigo`
 * adaptada, docs/04_team resolución de alcance: el owner da de alta al
 * integrante directamente, sin código de invitación).
 */
@Composable
fun AddMemberDialog(
    name: String,
    onNameChange: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        shape = AquaTrackTheme.shapes.doodle,
        containerColor = AquaTrackTheme.colors.surface,
        title = { Text(text = stringResource(Res.string.team_add_member_title)) },
        text = {
            NotebookTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(Res.string.team_add_member_name_label),
                placeholder = stringResource(Res.string.team_add_member_name_placeholder),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(Res.string.team_add_member_confirm),
                variant = DoodleButtonVariant.PRIMARY,
                enabled = name.isNotBlank(),
                onClick = onConfirmar,
            )
        },
        dismissButton = {
            PrimaryButton(
                text = stringResource(Res.string.team_add_member_cancel),
                variant = DoodleButtonVariant.SECONDARY,
                onClick = onCancelar,
            )
        },
    )
}
