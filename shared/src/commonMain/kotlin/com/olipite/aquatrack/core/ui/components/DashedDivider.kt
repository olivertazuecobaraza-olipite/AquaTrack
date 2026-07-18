package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults

/**
 * Separador discontinuo "tipo cuaderno" (DESIGN.md §5, `--color-paper-line`),
 * usado entre filas de un card (p. ej. `comp_selector_modalidad` de timer,
 * `comp_panel_filtros` de stats). Distinto de un `HorizontalDivider` sólido de
 * Material. Se convirtió en común al necesitarlo una segunda página
 * (`design/components/README.md`, regla de promoción).
 */
@Composable
fun DashedRowDivider(modifier: Modifier = Modifier) {
    val color = AquaTrackTheme.colors.paperLine
    Canvas(modifier = modifier.fillMaxWidth().height(DoodleDefaults.borderWidth)) {
        val y = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = DoodleDefaults.hairlineWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(DoodleDefaults.dashOn.toPx(), DoodleDefaults.dashOff.toPx()),
            ),
        )
    }
}

/**
 * Variante vertical del separador discontinuo (p. ej. entre columnas de
 * `comp_historial_rapido`).
 */
@Composable
fun DashedColumnDivider(modifier: Modifier = Modifier) {
    val color = AquaTrackTheme.colors.paperLine
    Canvas(modifier = modifier.fillMaxHeight().width(DoodleDefaults.borderWidth)) {
        val x = size.width / 2f
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = DoodleDefaults.hairlineWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(DoodleDefaults.dashOn.toPx(), DoodleDefaults.dashOff.toPx()),
            ),
        )
    }
}
