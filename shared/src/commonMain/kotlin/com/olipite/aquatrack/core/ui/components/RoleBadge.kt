package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_role_coach
import aquatrack.shared.generated.resources.team_role_owner
import aquatrack.shared.generated.resources.team_role_swimmer
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import org.jetbrains.compose.resources.stringResource

/**
 * Color de rotulador fijo por rol (ficha `common_badge_rol`: fuente ÚNICA del
 * mapeo rol→color, análogo a `estiloMarkerColor`).
 */
@Composable
fun roleColor(role: TeamRole): Color {
    val colors = AquaTrackTheme.colors
    return when (role) {
        TeamRole.OWNER -> colors.markerPurple
        TeamRole.COACH -> colors.accent
        TeamRole.SWIMMER -> colors.markerGreen
    }
}

/** Etiqueta legible del rol (Compose Resources, i18n). */
@Composable
fun roleLabel(role: TeamRole): String = stringResource(
    when (role) {
        TeamRole.OWNER -> Res.string.team_role_owner
        TeamRole.COACH -> Res.string.team_role_coach
        TeamRole.SWIMMER -> Res.string.team_role_swimmer
    },
)

/**
 * Badge(s) de rol (ficha `common_badge_rol`): un integrante puede tener
 * varios roles a la vez (`Set<TeamRole>`); se apilan en orden
 * Owner → Entrenador → Nadador.
 */
@Composable
fun RoleBadgeRow(roles: Set<TeamRole>, modifier: Modifier = Modifier) {
    val ordered = TeamRole.entries.filter { it in roles }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1)) {
        ordered.forEach { role ->
            Badge(text = roleLabel(role), tint = roleColor(role))
        }
    }
}
