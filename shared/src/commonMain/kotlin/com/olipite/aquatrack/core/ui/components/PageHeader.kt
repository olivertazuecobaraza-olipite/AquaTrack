package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme

/**
 * Encabezado de página común (ficha `common_encabezado_pagina`): título en
 * mayúsculas + emoji temático (fuente marker) y subtítulo secundario debajo. El
 * subtítulo puede cambiar según el estado de la pantalla (p. ej. timer); el
 * componente no lo interpreta, solo lo muestra. Reutilizable por my_stats,
 * timer, team y profile/settings.
 */
@Composable
fun PageHeader(
    title: String,
    subtitle: String,
    emoji: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = AquaTrackTheme.doodleType.pageTitleLarge,
                color = AquaTrackTheme.colors.ink,
            )
            Text(text = emoji, style = AquaTrackTheme.doodleType.pageTitleLarge)
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = AquaTrackTheme.colors.textSecondary,
        )
    }
}
