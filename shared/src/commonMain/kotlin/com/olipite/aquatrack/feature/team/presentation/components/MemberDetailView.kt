package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_member_detail_back
import aquatrack.shared.generated.resources.team_member_no_marks_emoji
import aquatrack.shared.generated.resources.team_member_no_marks_message
import aquatrack.shared.generated.resources.team_member_private_emoji
import aquatrack.shared.generated.resources.team_member_private_title
import aquatrack.shared.generated.resources.team_record_mark_action
import aquatrack.shared.generated.resources.team_record_mark_action_emoji
import com.olipite.aquatrack.core.ui.components.AvatarView
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.RoleBadgeRow
import com.olipite.aquatrack.core.ui.components.SwipeToDeleteCard
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.presentation.components.SessionCard
import org.jetbrains.compose.resources.stringResource

/**
 * Detalle de integrante (docs/04_team §3): sus marcas (reutiliza
 * `SessionCard` de my_times) o, si [canView] es falso (spec §2.2, privacidad
 * de `showTimesToTeam`), el estado "Perfil Privado".
 */
@Composable
fun MemberDetailView(
    member: TeamMember,
    marks: List<Marca>,
    canView: Boolean,
    canDelete: Boolean,
    onVolver: () -> Unit,
    onAnotarTiempo: () -> Unit,
    onEliminarMarca: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s3)) {
        Text(
            text = stringResource(Res.string.team_member_detail_back),
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = AquaTrackTheme.colors.accent,
            modifier = Modifier.clickable(onClick = onVolver),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s2), verticalAlignment = Alignment.CenterVertically) {
            AvatarView(displayName = member.displayName)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s1)) {
                Text(
                    text = member.displayName,
                    style = AquaTrackTheme.doodleType.sectionTitle,
                    color = AquaTrackTheme.colors.ink,
                )
                RoleBadgeRow(roles = member.roles)
            }
        }

        when {
            !canView -> EmptyState(
                emoji = stringResource(Res.string.team_member_private_emoji),
                message = stringResource(Res.string.team_member_private_title),
            )
            marks.isEmpty() -> EmptyState(
                emoji = stringResource(Res.string.team_member_no_marks_emoji),
                message = stringResource(Res.string.team_member_no_marks_message),
                action = {
                    PrimaryButton(
                        text = stringResource(Res.string.team_record_mark_action),
                        emoji = stringResource(Res.string.team_record_mark_action_emoji),
                        variant = DoodleButtonVariant.PRIMARY,
                        onClick = onAnotarTiempo,
                    )
                },
            )
            else -> {
                PrimaryButton(
                    text = stringResource(Res.string.team_record_mark_action),
                    emoji = stringResource(Res.string.team_record_mark_action_emoji),
                    variant = DoodleButtonVariant.PRIMARY,
                    onClick = onAnotarTiempo,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = bottomNavBarContentPadding()),
                    verticalArrangement = Arrangement.spacedBy(spacing.s2),
                ) {
                    items(marks, key = { it.id }) { marca ->
                        SwipeToDeleteCard(
                            onDelete = { onEliminarMarca(marca.id) },
                            enabled = canDelete,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SessionCard(marca = marca)
                        }
                    }
                }
            }
        }
    }
}
