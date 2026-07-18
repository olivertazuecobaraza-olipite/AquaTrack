package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt

/**
 * Tarjeta KPI común (ficha `common_tarjeta_kpi`): card tipo nota con emoji + etiqueta arriba, un
 * valor grande "escrito a mano" en color y un subtexto. La reutilizan my_times (Mejor tiempo /
 * Sesiones) y my_stats (Mejor tiempo / Promedio).
 *
 * Stateless. El [valueColor] lo fija cada página (convención en `common_tarjeta_kpi`); "sin dato"
 * se representa pasando el "—" ya resuelto como [value] con un color secundario. [subtitle] es
 * opcional: my_times siempre lo usa ("50m Libre", "este mes"); my_stats no tiene subtexto propio
 * por KPI (su ficha de página no lo define) y omite la línea por completo en vez de dejar un hueco
 * vacío reservado.
 */
@Composable
fun KpiCard(
    emoji: String,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tilt: Float = DoodleDefaults.tiltSmall,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    Column(
        modifier = modifier
            .doodleTilt(tilt)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3),
        verticalArrangement = Arrangement.spacedBy(spacing.s1),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s1)) {
            Text(text = emoji, style = MaterialTheme.typography.titleMedium)
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = AquaTrackTheme.colors.textPrimary,
            )
        }
        Text(
            text = value,
            style = AquaTrackTheme.doodleType.handAccent,
            color = valueColor,
            textAlign = TextAlign.Start,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AquaTrackTheme.colors.textSecondary,
            )
        }
    }
}
