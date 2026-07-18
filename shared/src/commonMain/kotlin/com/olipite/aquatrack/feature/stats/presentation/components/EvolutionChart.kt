package com.olipite.aquatrack.feature.stats.presentation.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.stats_chart_content_description
import aquatrack.shared.generated.resources.stats_chart_empty_by_filter
import aquatrack.shared.generated.resources.stats_chart_title
import aquatrack.shared.generated.resources.stats_chart_title_emoji
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.stats.domain.model.PuntoEvolucion
import com.olipite.aquatrack.feature.times.presentation.components.shortDate
import org.jetbrains.compose.resources.stringResource
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * Gráfico de evolución (ficha `comp_grafico_evolucion`): card tipo nota con
 * título, rejilla discontinua y una línea de trazo grueso que une los puntos.
 * **Un solo punto → solo el punto, sin línea** (spec §6). **Serie vacía**
 * (filtro sin coincidencias) → mensaje dentro del área de trazado, conservando
 * marco y título (distinto del vacío global de la pantalla, que sustituye toda
 * la tarjeta).
 *
 * Eje X posicional por índice (una marca = una posición), no una escala
 * temporal continua: coherente con "un punto por marca" (docs §3). Las
 * etiquetas de fecha se adelgazan cuando hay muchos puntos para no
 * amontonarse; el eje Y usa un máximo "redondo" en vez del máximo exacto.
 */
@Composable
fun EvolutionChart(
    serie: List<PuntoEvolucion>,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val shape = AquaTrackTheme.shapes.doodle
    val contentDescription = stringResource(Res.string.stats_chart_content_description)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .doodleTilt(DoodleDefaults.tiltSmall)
            .doodleShadow(shape)
            .background(AquaTrackTheme.colors.surface, shape)
            .doodleBorder(shape)
            .padding(spacing.s3)
            .semantics { this.contentDescription = contentDescription },
        verticalArrangement = Arrangement.spacedBy(spacing.s2),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s1)) {
            Text(text = stringResource(Res.string.stats_chart_title_emoji), style = AquaTrackTheme.doodleType.sectionTitle)
            Text(
                text = stringResource(Res.string.stats_chart_title),
                style = AquaTrackTheme.doodleType.sectionTitle,
                color = AquaTrackTheme.colors.ink,
            )
        }

        if (serie.isEmpty()) {
            EmptyPlotArea()
        } else {
            ChartCanvas(serie)
        }
    }
}

@Composable
private fun EmptyPlotArea() {
    Row(
        modifier = Modifier.fillMaxWidth().height(DoodleDefaults.chartHeight),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.stats_chart_empty_by_filter),
            style = MaterialTheme.typography.bodyMedium,
            color = AquaTrackTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun ChartCanvas(serie: List<PuntoEvolucion>) {
    val ink = AquaTrackTheme.colors.ink
    val accent = AquaTrackTheme.colors.accent
    val gridColor = AquaTrackTheme.colors.paperLine
    val textSecondary = AquaTrackTheme.colors.textSecondary
    val textMeasurer = rememberTextMeasurer()
    val axisLabelStyle = TextStyle(
        fontSize = MaterialTheme.typography.bodySmall.fontSize,
        color = textSecondary,
    )

    val yMax = niceCeiling(serie.maxOf { it.segundos })
    val yTicks = (0..Y_TICK_COUNT).map { it * yMax / Y_TICK_COUNT }
    val xLabelIndices = thinnedIndices(serie.size, MAX_X_LABELS)
    val xLabels = xLabelIndices.associateWith { shortDate(serie[it].fecha) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(DoodleDefaults.chartHeight),
    ) {
        val yAxisLabelWidth = DoodleDefaults.chartYAxisLabelWidth.toPx()
        val plotLeft = yAxisLabelWidth
        val plotRight = size.width
        val plotTop = 0f
        val plotBottom = size.height - DoodleDefaults.chartXAxisLabelHeight.toPx()
        val plotWidth = plotRight - plotLeft
        val plotHeight = plotBottom - plotTop

        fun xFor(index: Int): Float =
            if (serie.size == 1) plotLeft + plotWidth / 2f else plotLeft + plotWidth * index / (serie.size - 1)

        fun yFor(segundos: Double): Float =
            plotBottom - (plotHeight * (segundos / yMax)).toFloat()

        val dashEffect = PathEffect.dashPathEffect(
            floatArrayOf(DoodleDefaults.dashOn.toPx(), DoodleDefaults.dashOff.toPx()),
        )

        // Rejilla horizontal + etiquetas del eje Y.
        yTicks.forEach { tick ->
            val y = yFor(tick)
            drawLine(
                color = gridColor,
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = DoodleDefaults.hairlineWidth.toPx(),
                pathEffect = dashEffect,
            )
            val label = tick.toInt().toString()
            val layout = textMeasurer.measure(label, axisLabelStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(0f, y - layout.size.height / 2f),
            )
        }

        // Etiquetas del eje X (adelgazadas).
        xLabels.forEach { (index, label) ->
            val layout = textMeasurer.measure(label, axisLabelStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(xFor(index) - layout.size.width / 2f, plotBottom + DoodleDefaults.chartAxisLabelGap.toPx()),
            )
        }

        // Línea de la serie (solo con ≥2 puntos, spec §6 "un solo punto: sin línea").
        if (serie.size >= 2) {
            for (i in 0 until serie.size - 1) {
                drawLine(
                    color = accent,
                    start = Offset(xFor(i), yFor(serie[i].segundos)),
                    end = Offset(xFor(i + 1), yFor(serie[i + 1].segundos)),
                    strokeWidth = DoodleDefaults.borderWidth.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Puntos: relleno accent + contorno ink (ficha comp_grafico_evolucion).
        serie.forEachIndexed { index, punto ->
            val center = Offset(xFor(index), yFor(punto.segundos))
            drawCircle(color = accent, radius = DoodleDefaults.chartPointRadius.toPx(), center = center)
            drawCircle(
                color = ink,
                radius = DoodleDefaults.chartPointRadius.toPx(),
                center = center,
                style = Stroke(width = DoodleDefaults.hairlineWidth.toPx()),
            )
        }
    }
}

/**
 * Redondea [value] hacia arriba a un múltiplo "bonito" (1/2/5 × potencia de
 * 10), para que las etiquetas del eje Y sean legibles (`0, 85, 170…`) en vez
 * del máximo exacto de los datos.
 */
private fun niceCeiling(value: Double): Double {
    if (value <= 0.0) return 1.0
    val magnitude = 10.0.pow(floor(log10(value)))
    val normalized = value / magnitude
    val niceNormalized = when {
        normalized <= 1.0 -> 1.0
        normalized <= 2.0 -> 2.0
        normalized <= 5.0 -> 5.0
        else -> 10.0
    }
    return niceNormalized * magnitude
}

/**
 * Índices a etiquetar en el eje X: como mucho [maxLabels], siempre incluyendo
 * el primero y el último, para no amontonar fechas cuando hay muchos puntos.
 */
private fun thinnedIndices(count: Int, maxLabels: Int): List<Int> {
    if (count <= maxLabels) return (0 until count).toList()
    val step = (count - 1).toDouble() / (maxLabels - 1)
    return (0 until maxLabels).map { (it * step).toInt() }.distinct()
}

private const val Y_TICK_COUNT = 4
private const val MAX_X_LABELS = 5
