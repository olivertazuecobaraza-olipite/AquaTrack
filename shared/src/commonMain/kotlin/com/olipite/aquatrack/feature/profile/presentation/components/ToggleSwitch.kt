package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder

/**
 * Interruptor (ficha `comp_interruptor`): pista con borde de rotulador y
 * perilla circular que se desliza. ON = `--color-success`; OFF = tono papel
 * apagado. Deshabilitado (`enabled = false`) mientras `isSaving` (spec §6).
 */
@Composable
fun ToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AquaTrackTheme.colors
    val trackShape = AquaTrackTheme.shapes.pill
    val trackColor = if (checked) colors.success else colors.paperLine
    val maxOffset = DoodleDefaults.switchTrackWidth - DoodleDefaults.switchThumbSize - DoodleDefaults.switchThumbPadding * 2
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) maxOffset else 0.dp,
        animationSpec = tween(durationMillis = 150),
        label = "switchThumb",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .size(DoodleDefaults.switchTrackWidth, DoodleDefaults.switchTrackHeight)
            .background(trackColor, trackShape)
            .doodleBorder(trackShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) },
            )
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            },
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = DoodleDefaults.switchThumbPadding + thumbOffset)
                .size(DoodleDefaults.switchThumbSize)
                .background(colors.surface, AquaTrackTheme.shapes.pill)
                .doodleBorder(AquaTrackTheme.shapes.pill),
        )
    }
}

/** Opacidad mientras `isSaving` o deshabilitado (ficha: opacidad reducida). */
private const val DISABLED_ALPHA = 0.5f
