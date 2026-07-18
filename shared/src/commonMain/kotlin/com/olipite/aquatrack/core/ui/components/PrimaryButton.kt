package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow

/**
 * Variantes de color del botón sticker (ficha `common_boton_primario`). Todas comparten cuerpo
 * (borde tinta, radio doodle, sombra); solo cambia fondo/texto, siempre dentro de la caja de
 * rotuladores.
 */
enum class DoodleButtonVariant { PRIMARY, SECONDARY, SUCCESS, DANGER, PURPLE }

/**
 * Botón de acción común (ficha `common_boton_primario`): sticker con borde de rotulador, esquinas
 * doodle y sombra desplazada; emoji opcional + etiqueta en negrita. Stateless.
 *
 * Deshabilitado: opacidad reducida y sin sombra (ficha, sección Estados).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emoji: String? = null,
    variant: DoodleButtonVariant = DoodleButtonVariant.PRIMARY,
    enabled: Boolean = true,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    val background = variant.backgroundColor()
    val contentColor = variant.contentColor()

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .then(if (enabled) Modifier.doodleShadow(shape) else Modifier)
            .background(background, shape)
            .doodleBorder(shape)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = DoodleDefaults.minTouchTarget)
            .padding(horizontal = spacing.s4, vertical = spacing.s2),
        horizontalArrangement = Arrangement.spacedBy(spacing.s1, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji != null) {
            Text(text = emoji, style = MaterialTheme.typography.labelLarge, color = contentColor)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DoodleButtonVariant.backgroundColor(): Color {
    val colors = AquaTrackTheme.colors
    return when (this) {
        DoodleButtonVariant.PRIMARY -> colors.accent
        DoodleButtonVariant.SECONDARY -> colors.markerYellow
        DoodleButtonVariant.SUCCESS -> colors.success
        DoodleButtonVariant.DANGER -> colors.danger
        DoodleButtonVariant.PURPLE -> colors.markerPurple
    }
}

@Composable
private fun DoodleButtonVariant.contentColor(): Color {
    val colors = AquaTrackTheme.colors
    // La secundaria (amarillo) lleva texto en tinta; el resto, texto sobre crema (DESIGN.md §6).
    return if (this == DoodleButtonVariant.SECONDARY) colors.ink else colors.background
}

/** Opacidad del botón deshabilitado (ficha `common_boton_primario`, Estados). */
private const val DISABLED_ALPHA = 0.5f
