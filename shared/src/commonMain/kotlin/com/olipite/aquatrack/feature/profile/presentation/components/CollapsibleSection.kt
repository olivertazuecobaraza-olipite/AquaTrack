package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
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
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt

/**
 * Sección desplegable / acordeón (ficha `comp_seccion_desplegable`): card con
 * cabecera (emoji + título marker + chevron) que pliega/despliega su cuerpo.
 * La transición usa `animateContentSize` como aproximación orgánica del
 * wobble (DESIGN.md §8), igual criterio que el resto del theme.
 */
@Composable
fun CollapsibleSection(
    title: String,
    emoji: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    tilt: Float = DoodleDefaults.tiltSmall,
    content: @Composable () -> Unit,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(tilt)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .animateContentSize(animationSpec = tween(durationMillis = 200))
            .padding(spacing.s3),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.s1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = emoji, style = AquaTrackTheme.doodleType.sectionTitle)
                Text(
                    text = title,
                    style = AquaTrackTheme.doodleType.sectionTitle,
                    color = AquaTrackTheme.colors.ink,
                )
            }
            Text(
                text = if (expanded) "▴" else "▾",
                style = AquaTrackTheme.doodleType.sectionTitle,
                color = AquaTrackTheme.colors.ink,
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = spacing.s2),
                verticalArrangement = Arrangement.spacedBy(spacing.s2),
            ) {
                content()
            }
        }
    }
}
