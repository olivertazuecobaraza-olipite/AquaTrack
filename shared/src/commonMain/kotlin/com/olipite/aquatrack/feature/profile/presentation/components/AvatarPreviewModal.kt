package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.profile_avatar_placeholder_emoji
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import org.jetbrains.compose.resources.stringResource

/**
 * Modal de previsualización de avatar (ficha `comp_modal_avatar`): imagen
 * ampliada centrada sobre un velo; se cierra tocando fuera (comportamiento
 * por defecto de [Dialog], sin botón explícito). Sin avatar real todavía
 * (decisión 2026-07-08, docs §7.6): muestra el mismo placeholder ampliado.
 */
@Composable
fun AvatarPreviewModal(onDismiss: () -> Unit) {
    val shape = AquaTrackTheme.shapes.doodle
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .size(DoodleDefaults.avatarPreviewSize)
                .doodleShadow(shape)
                .background(AquaTrackTheme.colors.surface, shape)
                .doodleBorder(shape)
                .padding(AquaTrackTheme.spacing.s3),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.profile_avatar_placeholder_emoji),
                style = MaterialTheme.typography.displayLarge,
            )
        }
    }
}
