package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.profile_goals_empty_emoji
import aquatrack.shared.generated.resources.profile_goals_empty_message
import aquatrack.shared.generated.resources.timer_distance_option
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.ui.components.DashedRowDivider
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.profile.domain.model.Goal
import org.jetbrains.compose.resources.stringResource

/**
 * Lista de objetivos (ficha `comp_lista_objetivos`), solo lectura. En este
 * alcance [goals] siempre llega vacía (docs §7.3: sin feature de creación de
 * objetivos todavía) y se muestra [EmptyState]; el renderizado con datos
 * queda listo para cuando esa feature exista.
 */
@Composable
fun GoalsList(
    goals: List<Goal>,
    modifier: Modifier = Modifier,
) {
    if (goals.isEmpty()) {
        EmptyState(
            emoji = stringResource(Res.string.profile_goals_empty_emoji),
            message = stringResource(Res.string.profile_goals_empty_message),
            modifier = modifier.fillMaxWidth(),
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        goals.forEachIndexed { index, goal ->
            GoalRow(goal)
            if (index != goals.lastIndex) DashedRowDivider()
        }
    }
}

@Composable
private fun GoalRow(goal: Goal) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.timer_distance_option, goal.distanciaMetros) + " " + estiloLabel(goal.estilo),
            style = MaterialTheme.typography.bodyLarge,
            color = AquaTrackTheme.colors.textPrimary,
        )
        Text(
            text = TimeFormatter.format(goal.targetTime),
            style = AquaTrackTheme.doodleType.handAccent,
            color = AquaTrackTheme.colors.accent,
        )
    }
}
