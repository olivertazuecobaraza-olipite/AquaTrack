package com.olipite.aquatrack.feature.team.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.team_tab_members
import aquatrack.shared.generated.resources.team_tab_members_emoji
import aquatrack.shared.generated.resources.team_tab_ranking
import aquatrack.shared.generated.resources.team_tab_ranking_emoji
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.feature.team.domain.model.TeamTab
import org.jetbrains.compose.resources.stringResource

/**
 * Conmutador de pestañas del equipo (ficha `comp_pestanas_equipo`): navega
 * entre vistas dentro del panel (Ranking / Integrantes), no entre páginas.
 */
@Composable
fun TeamTabsRow(
    activeTab: TeamTab,
    onSelect: (TeamTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s1),
        horizontalArrangement = Arrangement.spacedBy(spacing.s1),
    ) {
        TabSegment(
            emoji = stringResource(Res.string.team_tab_ranking_emoji),
            label = stringResource(Res.string.team_tab_ranking),
            selected = activeTab == TeamTab.RANKING,
            onClick = { onSelect(TeamTab.RANKING) },
            modifier = Modifier.weight(1f),
        )
        TabSegment(
            emoji = stringResource(Res.string.team_tab_members_emoji),
            label = stringResource(Res.string.team_tab_members),
            selected = activeTab == TeamTab.MEMBERS,
            onClick = { onSelect(TeamTab.MEMBERS) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TabSegment(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AquaTrackTheme.colors
    val shape = AquaTrackTheme.shapes.pill
    Row(
        modifier = modifier
            .then(if (selected) Modifier.background(colors.accent, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = AquaTrackTheme.spacing.s1, horizontal = AquaTrackTheme.spacing.s2),
        horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = emoji)
        Text(
            text = label,
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = if (selected) colors.background else colors.ink,
        )
    }
}
