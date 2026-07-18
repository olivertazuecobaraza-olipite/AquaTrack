package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.doodleDashedBorder

/**
 * Estado vacío común (ficha `common_estado_vacio`): bloque con **borde discontinuo** ("recorte de
 * cuaderno", su rasgo distintivo frente al card normal), un doodle/emoji, un mensaje cálido y una
 * acción opcional. Lo reutilizan my_times, my_stats, team y profile.
 *
 * Stateless: la [action] es un slot componible (normalmente un [PrimaryButton]).
 */
@Composable
fun EmptyState(
    emoji: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleDashedBorder(shape)
            .padding(spacing.s4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        Text(text = emoji, style = AquaTrackTheme.doodleType.pageTitle)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = AquaTrackTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            action()
        }
    }
}
