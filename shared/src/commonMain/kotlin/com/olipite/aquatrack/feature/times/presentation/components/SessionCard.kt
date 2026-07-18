package com.olipite.aquatrack.feature.times.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_session_cd
import aquatrack.shared.generated.resources.my_times_session_meta
import com.olipite.aquatrack.core.common.TimeFormatter
import com.olipite.aquatrack.core.ui.components.StyleBadge
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.components.estiloMarkerColor
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.times.domain.model.Marca
import org.jetbrains.compose.resources.stringResource

/**
 * Tarjeta de sesión reciente (ficha `comp_tarjeta_sesion`): resume una [Marca]. Zona izquierda con
 * badge de estilo + fecha + "{distancia}m · {largos} largos"; zona derecha con el tiempo en
 * grande, fuente hand. Card tipo nota con inclinación leve.
 *
 * Color semántico (docs/01_my_times §4, resuelto): si [Marca.esPersonalBest] el badge y el tiempo
 * se pintan de `markerRed`; si no, ambos toman el color fijo de su [Marca.estilo]
 * ([estiloMarkerColor]). Badge y tiempo SIEMPRE comparten color.
 */
@Composable
fun SessionCard(
    marca: Marca,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tilt: Float = DoodleDefaults.tiltSmall,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    val accentColor: Color = if (marca.esPersonalBest) {
        AquaTrackTheme.colors.markerRed
    } else {
        estiloMarkerColor(marca.estilo)
    }
    val contentDescription = stringResource(
        Res.string.my_times_session_cd,
        estiloLabel(marca.estilo),
        shortDate(marca.fecha),
        TimeFormatter.format(marca.tiempo),
    )

    Row(
        modifier = modifier
            .doodleTilt(tilt)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { this.contentDescription = contentDescription }
            .padding(spacing.s3),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s1)) {
            StyleBadge(estilo = marca.estilo, tint = accentColor)
            Text(
                text = shortDate(marca.fecha),
                style = MaterialTheme.typography.bodyLarge,
                color = AquaTrackTheme.colors.textPrimary,
            )
            Text(
                text = stringResource(Res.string.my_times_session_meta, marca.distanciaMetros, marca.largos),
                style = MaterialTheme.typography.bodyMedium,
                color = AquaTrackTheme.colors.textSecondary,
            )
        }
        Text(
            text = TimeFormatter.format(marca.tiempo),
            style = AquaTrackTheme.doodleType.handAccent,
            color = accentColor,
        )
    }
}
