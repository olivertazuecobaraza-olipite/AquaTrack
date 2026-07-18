package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt

/**
 * Tarjeta de dato de solo lectura (ficha `comp_tarjeta_dato`): etiqueta
 * (emoji + texto) arriba, valor destacado debajo. [value] `null` muestra
 * [emptyValue] en color secundario (ficha: "Sin licencia", "Sin equipo").
 */
@Composable
fun DataCard(
    emoji: String,
    label: String,
    value: String?,
    emptyValue: String,
    modifier: Modifier = Modifier,
    tilt: Float = DoodleDefaults.tiltSmall,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(tilt)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s1)) {
            Text(text = emoji, style = MaterialTheme.typography.bodyMedium, color = AquaTrackTheme.colors.textSecondary)
            Text(
                text = label,
                style = AquaTrackTheme.doodleType.handAccentSmall,
                color = AquaTrackTheme.colors.textSecondary,
            )
        }
        Text(
            text = value ?: emptyValue,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = if (value != null) AquaTrackTheme.colors.textPrimary else AquaTrackTheme.colors.textSecondary,
        )
    }
}
