package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_create_action
import aquatrack.shared.generated.resources.team_create_action_emoji
import aquatrack.shared.generated.resources.team_create_label
import aquatrack.shared.generated.resources.team_create_placeholder
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.NotebookTextField
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import org.jetbrains.compose.resources.stringResource

/**
 * Formulario de creación de equipo (docs/04_team §1, resolución de alcance:
 * sustituye a `comp_formulario_codigo`, del que reutiliza el mismo lenguaje
 * visual — card nota + `NotebookTextField` + botón ancho — para el nombre del
 * equipo en vez de un código de invitación).
 */
@Composable
fun CreateTeamForm(
    name: String,
    onNameChange: (String) -> Unit,
    nameError: Boolean,
    isCreating: Boolean,
    onCrear: () -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        Text(
            text = stringResource(Res.string.team_create_label),
            style = AquaTrackTheme.doodleType.sectionTitle,
            color = AquaTrackTheme.colors.ink,
        )
        NotebookTextField(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(Res.string.team_create_label),
            placeholder = stringResource(Res.string.team_create_placeholder),
            isError = nameError,
            enabled = !isCreating,
        )
        PrimaryButton(
            text = stringResource(Res.string.team_create_action),
            emoji = stringResource(Res.string.team_create_action_emoji),
            variant = DoodleButtonVariant.PRIMARY,
            onClick = onCrear,
            enabled = !isCreating,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
