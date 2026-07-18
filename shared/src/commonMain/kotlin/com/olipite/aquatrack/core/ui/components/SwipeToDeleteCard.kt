package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.common_delete_cancel_action
import aquatrack.shared.generated.resources.common_delete_confirm_action
import aquatrack.shared.generated.resources.common_delete_confirm_message
import aquatrack.shared.generated.resources.common_delete_confirm_title
import aquatrack.shared.generated.resources.common_delete_swipe_emoji
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Envoltorio de swipe-to-delete (ficha `design/common/common_swipe_eliminar.md`):
 * desliza el contenido lateralmente para revelar un fondo de aviso con papelera;
 * al completar el gesto NO borra directamente — abre un diálogo de confirmación
 * (borrado definitivo, sin papelera de reciclaje real). Si se cancela, la card
 * vuelve a su sitio ([rememberSwipeToDismissBoxState.reset]).
 *
 * Reutilizado por `my_times` (marca propia, siempre `enabled`) y por el detalle
 * de nadador de `team` (`enabled` solo si el usuario es owner/entrenador).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteCard(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        content()
        return
    }

    var showConfirmDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dismissState = rememberSwipeToDismissBoxState()

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                showConfirmDialog = false
                scope.launch { dismissState.reset() }
            },
            shape = AquaTrackTheme.shapes.doodle,
            containerColor = AquaTrackTheme.colors.surface,
            title = { Text(text = stringResource(Res.string.common_delete_confirm_title)) },
            text = { Text(text = stringResource(Res.string.common_delete_confirm_message)) },
            confirmButton = {
                PrimaryButton(
                    text = stringResource(Res.string.common_delete_confirm_action),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = {
                        showConfirmDialog = false
                        onDelete()
                    },
                )
            },
            dismissButton = {
                PrimaryButton(
                    text = stringResource(Res.string.common_delete_cancel_action),
                    variant = DoodleButtonVariant.SECONDARY,
                    onClick = {
                        showConfirmDialog = false
                        scope.launch { dismissState.reset() }
                    },
                )
            },
        )
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        onDismiss = { showConfirmDialog = true },
        backgroundContent = {
            val alignment = if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AquaTrackTheme.colors.danger, AquaTrackTheme.shapes.doodle)
                    .padding(horizontal = AquaTrackTheme.spacing.s3),
                contentAlignment = alignment,
            ) {
                Text(
                    text = stringResource(Res.string.common_delete_swipe_emoji),
                    style = AquaTrackTheme.doodleType.handAccent,
                )
            }
        },
    ) {
        content()
    }
}
