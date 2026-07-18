package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_kpi_empty_value
import aquatrack.shared.generated.resources.profile_history_best_emoji
import aquatrack.shared.generated.resources.profile_history_best_label
import aquatrack.shared.generated.resources.profile_history_sessions_emoji
import aquatrack.shared.generated.resources.profile_history_sessions_label
import aquatrack.shared.generated.resources.profile_history_strokes_emoji
import aquatrack.shared.generated.resources.profile_history_strokes_label
import aquatrack.shared.generated.resources.profile_history_title
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.ui.components.DashedColumnDivider
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.profile.domain.model.QuickHistory
import org.jetbrains.compose.resources.stringResource

/**
 * Historial rápido (ficha `comp_historial_rapido`): card con título y tres
 * columnas de métricas separadas por líneas discontinuas verticales.
 */
@Composable
fun QuickHistoryCard(
    quickHistory: QuickHistory,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodleAlt
    val sinDato = stringResource(Res.string.my_times_kpi_empty_value)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltMedium)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        Text(
            text = stringResource(Res.string.profile_history_title),
            style = AquaTrackTheme.doodleType.sectionTitle,
            color = AquaTrackTheme.colors.ink,
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(DoodleDefaults.quickHistoryRowHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HistoryColumn(
                emoji = stringResource(Res.string.profile_history_sessions_emoji),
                value = quickHistory.sessions.toString(),
                label = stringResource(Res.string.profile_history_sessions_label),
                modifier = Modifier.weight(1f),
            )
            DashedColumnDivider()
            HistoryColumn(
                emoji = stringResource(Res.string.profile_history_best_emoji),
                value = quickHistory.bestTime?.let(TimeFormatter::format) ?: sinDato,
                label = stringResource(Res.string.profile_history_best_label),
                modifier = Modifier.weight(1f),
            )
            DashedColumnDivider()
            HistoryColumn(
                emoji = stringResource(Res.string.profile_history_strokes_emoji),
                value = quickHistory.strokes.toString(),
                label = stringResource(Res.string.profile_history_strokes_label),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HistoryColumn(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
    ) {
        Text(text = emoji, style = MaterialTheme.typography.titleMedium)
        Text(
            text = value,
            style = AquaTrackTheme.doodleType.handAccent,
            color = AquaTrackTheme.colors.accent,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AquaTrackTheme.colors.textSecondary,
        )
    }
}
