package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_invite_code_label
import aquatrack.shared.generated.resources.team_members_count
import aquatrack.shared.generated.resources.team_members_count_emoji
import com.olipite.aquatrack.core.ui.components.Badge
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import org.jetbrains.compose.resources.stringResource

/**
 * Cabecera del equipo (ficha `comp_cabecera_equipo`): nombre, código de
 * invitación (visible para compartir en el futuro modo online, docs/04_team
 * §1) y contador de miembros.
 */
@Composable
fun TeamHeaderCard(
    teamName: String,
    inviteCode: String,
    memberCount: Int,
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
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        Text(
            text = teamName,
            style = AquaTrackTheme.doodleType.pageTitle,
            color = AquaTrackTheme.colors.ink,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s2), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.team_invite_code_label),
                style = AquaTrackTheme.doodleType.handAccentSmall,
                color = AquaTrackTheme.colors.textSecondary,
            )
            Badge(text = inviteCode, tint = AquaTrackTheme.colors.markerYellow)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s1), verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(Res.string.team_members_count_emoji))
            Text(
                text = stringResource(Res.string.team_members_count, memberCount),
                style = MaterialTheme.typography.bodyMedium,
                color = AquaTrackTheme.colors.textSecondary,
            )
        }
    }
}
