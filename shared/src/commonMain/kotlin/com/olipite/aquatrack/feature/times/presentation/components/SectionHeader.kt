package com.olipite.aquatrack.feature.times.presentation.components

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme

/**
 * Encabezado de sección (ficha `comp_encabezado_seccion`): título en fuente marker con un
 * **subrayado a mano** tipo resaltador amarillo bajo el texto (imita `.hand-underline` de
 * DESIGN.md, no una línea recta). El resaltador cubre solo el ancho del texto. Stateless.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    val highlight = AquaTrackTheme.colors.markerYellow
    Text(
        text = title,
        style = AquaTrackTheme.doodleType.sectionTitle,
        color = AquaTrackTheme.colors.ink,
        modifier = modifier
            .wrapContentWidth()
            .drawBehind {
                // Trazo de resaltador: banda redondeada sobre el tercio inferior del texto.
                val bandHeight = size.height * HIGHLIGHT_HEIGHT_FRACTION
                drawRoundRect(
                    color = highlight.copy(alpha = HIGHLIGHT_ALPHA),
                    topLeft = Offset(x = 0f, y = size.height - bandHeight),
                    size = Size(width = size.width, height = bandHeight),
                    cornerRadius = CornerRadius(bandHeight / 2f, bandHeight / 2f),
                )
            },
    )
}

/** Opacidad ~0.6 del resaltador (ficha `comp_encabezado_seccion`). */
private const val HIGHLIGHT_ALPHA = 0.6f

/** Fracción de la altura del texto que cubre la banda del resaltador. */
private const val HIGHLIGHT_HEIGHT_FRACTION = 0.4f
