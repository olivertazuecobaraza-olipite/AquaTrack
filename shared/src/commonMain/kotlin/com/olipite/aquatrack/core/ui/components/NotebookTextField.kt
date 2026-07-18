package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults

/**
 * Campo de texto de cuaderno (ficha `common_campo_texto`): sin caja, línea
 * inferior discontinua que pasa a sólida `--color-accent` al enfocar. Input
 * base de todos los formularios de la app (profile, team); común desde el
 * primer uso repetido (ficha ya lo declaraba candidato).
 */
@Composable
fun NotebookTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
) {
    val colors = AquaTrackTheme.colors
    val spacing = AquaTrackTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val lineColor = when {
        isError -> colors.danger
        isFocused -> colors.accent
        else -> colors.ink
    }
    val solidLine = isFocused || isError

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            if (value.isEmpty() && placeholder != null) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = spacing.s1),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                interactionSource = interactionSource,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.s1)
                    .drawBehind {
                        val y = size.height
                        if (solidLine) {
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = DoodleDefaults.hairlineWidth.toPx() * 2,
                            )
                        } else {
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = DoodleDefaults.hairlineWidth.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(DoodleDefaults.dashOn.toPx(), DoodleDefaults.dashOff.toPx()),
                                ),
                            )
                        }
                    },
            )
        }
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.danger,
            )
        }
    }
}
