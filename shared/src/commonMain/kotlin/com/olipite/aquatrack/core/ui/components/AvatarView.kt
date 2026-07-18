package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleColors
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder

/**
 * Avatar común (ficha `common_avatar`): retrato circular con marco de
 * rotulador. Sin foto real todavía en ningún flujo de la app (decisión de
 * Fase 4 §7.6): siempre usa el fallback de iniciales sobre un tinte de la
 * caja de rotuladores, derivado del nombre para dar variedad sin salirse de
 * la paleta.
 */
@Composable
fun AvatarView(
    displayName: String,
    modifier: Modifier = Modifier,
    diameter: Dp = DoodleDefaults.avatarRowSize,
) {
    val colors = AquaTrackTheme.colors
    val shape = AquaTrackTheme.shapes.pill
    val tint = initialsTint(displayName, colors)

    Box(
        modifier = modifier
            .size(diameter)
            .background(tint.copy(alpha = TINT_ALPHA), shape)
            .doodleBorder(shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initialsOf(displayName),
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = colors.ink,
        )
    }
}

private fun initialsOf(displayName: String): String {
    val trimmed = displayName.trim()
    if (trimmed.isEmpty()) return "?"
    val parts = trimmed.split(" ").filter { it.isNotEmpty() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        else -> parts[0].take(INITIAL_SINGLE_WORD_LENGTH).uppercase()
    }
}

@Composable
private fun initialsTint(
    displayName: String,
    colors: DoodleColors,
): Color {
    val palette = listOf(colors.markerBlue, colors.markerGreen, colors.markerPurple, colors.markerYellow)
    val index = displayName.hashCode().let { if (it < 0) -it else it } % palette.size
    return palette[index]
}

private const val TINT_ALPHA = 0.25f
private const val INITIAL_SINGLE_WORD_LENGTH = 2
