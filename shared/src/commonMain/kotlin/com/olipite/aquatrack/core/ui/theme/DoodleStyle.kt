package com.olipite.aquatrack.core.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * Constantes de estilo "firma" de `design/DESIGN.md` §5 y §8, materializadas una sola vez.
 */
object DoodleDefaults {
    /** --border-width: 2px, trazo grueso de rotulador. */
    val borderWidth: Dp = 2.dp

    /** Área de toque mínima cómoda (accesibilidad, DESIGN.md §9 y reglas §3.7). */
    val minTouchTarget: Dp = 48.dp

    /** Inset vertical fino de las píldoras/badge (DESIGN.md: 2px vertical en el badge de estilo). */
    val badgeVerticalPadding: Dp = 2.dp

    /** Trazo fino para separadores discontinuos (p. ej. entre filas de un card, DESIGN.md §5). */
    val hairlineWidth: Dp = 1.dp

    // ---- Gráfico de evolución (comp_grafico_evolucion): la ficha fija color/trazo, no
    // dimensiones exactas de layout; se centralizan aquí para no dispersar `dp` por el
    // componente (única fuente de valores dimensionales, igual que el resto de tokens). ----

    /** Alto del área de trazado del gráfico de líneas. */
    val chartHeight: Dp = 200.dp

    /** Radio de los puntos de la serie (relleno + contorno ink). */
    val chartPointRadius: Dp = 5.dp

    /** Ancho reservado para las etiquetas numéricas del eje Y. */
    val chartYAxisLabelWidth: Dp = 28.dp

    /** Alto reservado para las etiquetas de fecha del eje X. */
    val chartXAxisLabelHeight: Dp = 16.dp

    /** Separación entre el trazado y la etiqueta de fecha del eje X. */
    val chartAxisLabelGap: Dp = 4.dp

    // ---- Interruptor (comp_interruptor): la ficha fija color/borde, no dimensiones exactas. ----

    /** Ancho de la pista del interruptor. */
    val switchTrackWidth: Dp = 48.dp

    /** Alto de la pista del interruptor. */
    val switchTrackHeight: Dp = 26.dp

    /** Diámetro de la perilla del interruptor. */
    val switchThumbSize: Dp = 20.dp

    /** Margen entre la perilla y el borde de la pista. */
    val switchThumbPadding: Dp = 3.dp

    /** Alto de la fila de columnas de `comp_historial_rapido`. */
    val quickHistoryRowHeight: Dp = 72.dp

    /** Diámetro del avatar en la tarjeta de perfil (`comp_tarjeta_perfil`). */
    val avatarSize: Dp = 72.dp

    /** Tamaño del avatar ampliado en el modal de previsualización (`comp_modal_avatar`). */
    val avatarPreviewSize: Dp = 220.dp

    /** Diámetro del avatar en filas de lista (`comp_fila_ranking`, `comp_fila_integrante`), más pequeño que `avatarSize`. */
    val avatarRowSize: Dp = 40.dp

    /** --shadow-sketch: desplazamiento 2px 3px (sólido, NO difuso). */
    val shadowOffset: DpOffset = DpOffset(2.dp, 3.dp)

    /** Opacidad de la sombra-sketch: rgba(ink, 0.15). */
    const val shadowAlpha: Float = 0.15f

    /** Inclinaciones leves permitidas por DESIGN.md §4 (-2° a 2°). */
    const val tiltSmall: Float = -0.5f
    const val tiltMedium: Float = -1f

    /** Amplitud del wobble de DESIGN.md §8 (keyframes ±1.5°). */
    const val wobbleMax: Float = 1.5f

    /** Trazo discontinuo del "recorte de cuaderno" (estado vacío, DESIGN.md §5/§7): guion / hueco. */
    val dashOn: Dp = 8.dp
    val dashOff: Dp = 6.dp

    /** Tamaño del icono en cada pestaña de `BottomNavBar` (`common_barra_navegacion`). */
    val navIconSize: Dp = 22.dp

    /**
     * Alto visual de `BottomNavBar`: `minTouchTarget` (48dp) + 2×8dp de padding interno
     * del contenedor "surface" + 2×8dp de padding externo del contenedor "nota"
     * (`Spacing.s1` = 8dp, ver `Spacing.kt`). NO incluye el inset `safeDrawing` del
     * sistema (barra de gestos / home indicator), que varía por dispositivo y se suma
     * aparte — ver `bottomNavBarContentPadding()` en `core/ui/components`.
     *
     * `BottomNavBar` flota sobre el contenido sin reservar espacio de layout
     * (`common_barra_navegacion.md`: no se usa `Scaffold(bottomBar = ...)`), así que
     * toda pantalla con scroll debe añadir este hueco al final de su contenido para que
     * el último elemento no quede oculto tras la barra.
     */
    val bottomNavBarHeight: Dp = 80.dp

    /**
     * Espaciado entre líneas del fondo tipo cuaderno (`common_fondo_cuaderno`). No reutiliza la
     * escala `Spacing` porque tiene otro propósito semántico: mide la cadencia visual de un
     * patrón decorativo de fondo, no separación entre elementos de layout.
     */
    val notebookLineSpacing: Dp = 32.dp

    /**
     * Spring con ligero rebote para la píldora deslizante de `BottomNavBar`: DESIGN.md §8 pide
     * evitar el "slide preciso" tecnológico, así que el desplazamiento prioriza un rebote físico
     * sutil ("casero") sobre una curva de easing lineal perfecta.
     */
    fun <T> navPillSpring(): SpringSpec<T> = spring(dampingRatio = 0.75f, stiffness = 380f)
}

/**
 * Sombra-sketch de DESIGN.md §5: NO es una sombra difusa de profundidad, sino un duplicado
 * **sólido** del contorno desplazado ("como si el trazo se hubiera repasado dos veces").
 * Por eso se dibuja con [drawBehind] recreando el [Shape], no con `Modifier.shadow` (que difumina).
 */
fun Modifier.sketchShadow(
    shape: Shape,
    color: Color,
    offset: DpOffset = DoodleDefaults.shadowOffset,
): Modifier = this.drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(left = offset.x.toPx(), top = offset.y.toPx()) {
        drawOutline(outline, color = color)
    }
}

/** Conveniencia @Composable: sombra-sketch con el color de tinta del theme al 15%. */
@Composable
fun Modifier.doodleShadow(
    shape: Shape,
    color: Color = LocalDoodleColors.current.ink.copy(alpha = DoodleDefaults.shadowAlpha),
    offset: DpOffset = DoodleDefaults.shadowOffset,
): Modifier = this.sketchShadow(shape, color, offset)

/** Borde de rotulador de DESIGN.md §5: 2px, color tinta, sobre la forma indicada. */
@Composable
fun Modifier.doodleBorder(
    shape: Shape,
    color: Color = LocalDoodleColors.current.ink,
    width: Dp = DoodleDefaults.borderWidth,
): Modifier = this.border(width, color, shape)

/**
 * Borde **discontinuo** (dashed) de DESIGN.md §5/§7: el rasgo distintivo del "recorte de
 * cuaderno" del estado vacío (lo diferencia del card normal, de borde continuo). Se dibuja
 * recreando el contorno de la [shape] con un [Stroke] y `dashPathEffect`, ya que
 * `Modifier.border` no admite trazo discontinuo.
 */
@Composable
fun Modifier.doodleDashedBorder(
    shape: Shape,
    color: Color = LocalDoodleColors.current.ink,
    width: Dp = DoodleDefaults.borderWidth,
): Modifier = this.drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    val stroke = Stroke(
        width = width.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            floatArrayOf(DoodleDefaults.dashOn.toPx(), DoodleDefaults.dashOff.toPx()),
        ),
    )
    drawOutline(outline, color = color, style = stroke)
}

/** Inclinación leve fija (DESIGN.md §4): rota el elemento unos pocos grados. */
fun Modifier.doodleTilt(degrees: Float = DoodleDefaults.tiltSmall): Modifier =
    this.graphicsLayer { rotationZ = degrees }

/**
 * Wobble de DESIGN.md §8: bamboleo de micro-interacción. Aproximación de Fase 0 — inclina hacia
 * [maxDegrees] cuando [active] es true y vuelve a 0 al soltar (spring/tween corto), en lugar de la
 * oscilación completa 0 → -1.5° → +1.5° → 0 del keyframe CSS. Suficiente como helper reutilizable;
 * la oscilación completa puede añadirse en fases posteriores si un componente la necesita.
 */
@Composable
fun Modifier.wobble(active: Boolean, maxDegrees: Float = DoodleDefaults.wobbleMax): Modifier {
    val angle by animateFloatAsState(
        targetValue = if (active) maxDegrees else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "wobble",
    )
    return this.graphicsLayer { rotationZ = angle }
}

/**
 * Fondo tipo "papel de cuaderno" de `design/common/common_fondo_cuaderno.md`: color base sólido
 * más líneas horizontales sutiles de borde a borde, espaciadas regularmente. Se aplica UNA sola
 * vez en el contenedor raíz de la app (no por pantalla): es la capa más profunda, fija bajo el
 * contenido con scroll, igual que la barra de navegación flotante permanece fija encima.
 */
fun Modifier.notebookLines(
    backgroundColor: Color,
    lineColor: Color,
    lineSpacing: Dp = DoodleDefaults.notebookLineSpacing,
    lineWidth: Dp = DoodleDefaults.hairlineWidth,
): Modifier = this.drawBehind {
    drawRect(color = backgroundColor)
    val spacingPx = lineSpacing.toPx()
    val strokeWidthPx = lineWidth.toPx()
    var y = spacingPx
    while (y < size.height) {
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidthPx,
        )
        y += spacingPx
    }
}

/** Conveniencia @Composable: fondo de cuaderno con los tokens de color del theme. */
@Composable
fun Modifier.notebookBackground(): Modifier = this.notebookLines(
    backgroundColor = LocalDoodleColors.current.background,
    lineColor = LocalDoodleColors.current.paperLine,
)
