package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_member_you_suffix
import com.olipite.aquatrack.core.ui.components.AvatarView
import com.olipite.aquatrack.core.ui.components.RoleBadgeRow
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import org.jetbrains.compose.resources.stringResource

/**
 * Fila de integrante (ficha `comp_fila_integrante`): avatar, nombre y roles.
 * Navega al detalle del integrante al pulsarla.
 */
@Composable
fun MemberRow(
    member: TeamMember,
    isCurrentUser: Boolean,
    onClick: () -> Unit,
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
            .clickable(onClick = onClick)
            .padding(spacing.s3),
        horizontalArrangement = Arrangement.spacedBy(spacing.s2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarView(displayName = member.displayName)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s1)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s1), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = member.displayName,
                    style = AquaTrackTheme.doodleType.handAccentSmall,
                    color = AquaTrackTheme.colors.ink,
                )
                if (isCurrentUser) {
                    Text(
                        text = stringResource(Res.string.team_member_you_suffix),
                        style = AquaTrackTheme.doodleType.handAccentSmall,
                        color = AquaTrackTheme.colors.textSecondary,
                    )
                }
            }
            RoleBadgeRow(roles = member.roles)
        }
    }
}
