package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme

/**
 * Contenido placeholder mínimo y reutilizable para las pantallas de Fase 0. Muestra el título
 * de la página (tipografía marker del theme) y un subtítulo, sobre el fondo papel. Se reemplaza
 * por la UI real de cada página en las Fases 1-5.
 *
 * Stateless: recibe únicamente los textos ya resueltos.
 */
@Composable
fun PagePlaceholder(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AquaTrackTheme.colors.background)
            .padding(AquaTrackTheme.spacing.s4),
        verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
    ) {
        Text(
            text = title,
            style = AquaTrackTheme.doodleType.pageTitle,
            color = AquaTrackTheme.colors.ink,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = AquaTrackTheme.colors.textSecondary,
        )
    }
}
