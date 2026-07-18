package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.profile_avatar_content_description
import aquatrack.shared.generated.resources.profile_avatar_placeholder_emoji
import aquatrack.shared.generated.resources.profile_edit_full_name_error
import aquatrack.shared.generated.resources.profile_edit_full_name_label
import aquatrack.shared.generated.resources.profile_edit_username_error
import aquatrack.shared.generated.resources.profile_edit_username_label
import com.olipite.aquatrack.core.ui.components.Badge
import com.olipite.aquatrack.core.ui.components.NotebookTextField
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import org.jetbrains.compose.resources.stringResource

/**
 * Tarjeta de perfil (ficha `comp_tarjeta_perfil`): avatar interactivo
 * (toque/pulsación larga, spec §3) + nombre/rol, o campos editables en modo
 * edición (spec §4).
 */
@Composable
fun ProfileCard(
    fullName: String,
    role: String,
    isEditing: Boolean,
    editName: String,
    editUsername: String,
    editFullNameError: Boolean,
    editUsernameError: Boolean,
    isSaving: Boolean,
    onAvatarTap: () -> Unit,
    onAvatarLongPress: () -> Unit,
    onEditNameChange: (String) -> Unit,
    onEditUsernameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltSmall)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        verticalAlignment = Alignment.Top,
    ) {
        Avatar(onTap = onAvatarTap, onLongPress = onAvatarLongPress)

        if (isEditing) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.s2),
            ) {
                NotebookTextField(
                    value = editName,
                    onValueChange = onEditNameChange,
                    label = stringResource(Res.string.profile_edit_full_name_label),
                    isError = editFullNameError,
                    errorMessage = stringResource(Res.string.profile_edit_full_name_error),
                    enabled = !isSaving,
                )
                NotebookTextField(
                    value = editUsername,
                    onValueChange = onEditUsernameChange,
                    label = stringResource(Res.string.profile_edit_username_label),
                    isError = editUsernameError,
                    errorMessage = stringResource(Res.string.profile_edit_username_error),
                    enabled = !isSaving,
                )
            }
        } else {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.s1),
            ) {
                Text(
                    text = fullName,
                    style = AquaTrackTheme.doodleType.pageTitle,
                    color = AquaTrackTheme.colors.ink,
                )
                Badge(text = role, tint = AquaTrackTheme.colors.markerBlue)
            }
        }
    }
}

@Composable
private fun Avatar(onTap: () -> Unit, onLongPress: () -> Unit) {
    val shape = AquaTrackTheme.shapes.pill
    val contentDescription = stringResource(Res.string.profile_avatar_content_description)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(DoodleDefaults.avatarSize)
            .background(AquaTrackTheme.colors.background, shape)
            .doodleBorder(shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap,
                onLongClick = onLongPress,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.profile_avatar_placeholder_emoji),
            style = MaterialTheme.typography.headlineLarge,
        )
    }
}
