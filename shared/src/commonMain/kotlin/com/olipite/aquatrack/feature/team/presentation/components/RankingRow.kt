package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.ui.components.AvatarView
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.team.domain.model.RankingEntry

/**
 * Fila de ranking (ficha `comp_fila_ranking`): posición, avatar, nombre y
 * récord personal del filtro activo. El podio (1º-3º) recibe destaque de
 * color; el resto usa `--color-ink` para la posición.
 */
@Composable
fun RankingRow(
    position: Int,
    entry: RankingEntry,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    val colors = AquaTrackTheme.colors
    val positionColor = when (position) {
        1 -> colors.warning
        2 -> colors.markerBlue
        3 -> colors.markerPurple
        else -> colors.ink
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltSmall)
            .doodleShadow(shape)
            .background(colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$position",
            style = AquaTrackTheme.doodleType.handAccent,
            color = positionColor,
        )
        AvatarView(displayName = entry.displayName)
        Text(
            text = entry.displayName,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = TimeFormatter.format(entry.bestTime),
            style = AquaTrackTheme.doodleType.handAccent,
            color = colors.accent,
        )
    }
}
