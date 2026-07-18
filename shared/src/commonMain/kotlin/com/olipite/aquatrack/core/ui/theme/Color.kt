package com.olipite.aquatrack.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Materialización única de la paleta de `design/DESIGN.md` §2.
 *
 * Estos literales `Color(0xFF…)` son la ÚNICA aparición permitida de colores hardcodeados
 * en todo el código: fuera de este fichero, todo color sale del theme (M3 [ColorScheme] o
 * [DoodleColors]). La regla de oro de DESIGN.md: "caja de rotuladores" cálida y desaturada.
 */
// ---- Base tipo papel ----
private val Paper = Color(0xFFFDF8EF)      // --color-bg: papel crema, nunca blanco puro
private val SurfaceWhite = Color(0xFFFFFFFF) // --color-surface
private val PaperLine = Color(0xFFD8CFC0)   // --color-paper-line: líneas de cuaderno

// ---- Tinta / trazo ----
private val Ink = Color(0xFF2B2620)         // --color-ink: negro cálido de rotulador

// ---- Paleta tipo rotulador/acuarela ----
private val MarkerRed = Color(0xFFE85D4C)    // --color-marker-red
private val MarkerYellow = Color(0xFFF2B84B) // --color-marker-yellow
private val MarkerGreen = Color(0xFF6FAE7C)  // --color-marker-green
private val MarkerBlue = Color(0xFF5B8DBE)   // --color-marker-blue (= acento)
private val MarkerPurple = Color(0xFF9B7FC7) // --color-marker-purple

// ---- Acento funcional (el "rotulador favorito") ----
private val AccentHover = Color(0xFF4A76A3) // --color-accent-hover

// ---- Texto ----
private val TextSecondary = Color(0xFF6B6255) // --color-text-secondary

/**
 * Tokens de color de DESIGN.md que Material 3 no cubre limpiamente (líneas de papel, los 5
 * rotuladores, hover de acento, texto secundario, semánticos). Se exponen vía
 * [LocalDoodleColors] para que las pantallas tengan una API de tokens estable e independiente
 * del mapeo concreto a [ColorScheme].
 */
@Immutable
data class DoodleColors(
    val background: Color,
    val surface: Color,
    val paperLine: Color,
    val ink: Color,
    val markerRed: Color,
    val markerYellow: Color,
    val markerGreen: Color,
    val markerBlue: Color,
    val markerPurple: Color,
    val accent: Color,
    val accentHover: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
)

/** Instancia clara (única por ahora; el modo oscuro se añadiría como variante futura). */
internal val LightDoodleColors = DoodleColors(
    background = Paper,
    surface = SurfaceWhite,
    paperLine = PaperLine,
    ink = Ink,
    markerRed = MarkerRed,
    markerYellow = MarkerYellow,
    markerGreen = MarkerGreen,
    markerBlue = MarkerBlue,
    markerPurple = MarkerPurple,
    accent = MarkerBlue,             // --color-accent: var(--color-marker-blue)
    accentHover = AccentHover,
    textPrimary = Ink,               // --color-text-primary: var(--color-ink)
    textSecondary = TextSecondary,
    success = MarkerGreen,           // --color-success: var(--color-marker-green)
    warning = MarkerYellow,          // --color-warning: var(--color-marker-yellow)
    danger = MarkerRed,              // --color-danger: var(--color-marker-red)
)

/** CompositionLocal con los tokens doodle; se provee en [AquaTrackTheme]. */
internal val LocalDoodleColors = staticCompositionLocalOf<DoodleColors> {
    error("DoodleColors no provisto: envuelve la UI en AquaTrackTheme { }")
}

/**
 * Mapeo de la paleta doodle al [ColorScheme] de Material 3, para que los componentes M3
 * hereden la estética papel/rotulador. Solo esquema claro (DESIGN.md no define modo oscuro).
 */
internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = MarkerBlue,            // acento
    onPrimary = Paper,               // texto sobre acento = crema (btn-primary de DESIGN.md §6)
    primaryContainer = MarkerBlue,
    onPrimaryContainer = Paper,
    secondary = MarkerGreen,
    onSecondary = Paper,
    tertiary = MarkerPurple,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = PaperLine,
    onSurfaceVariant = TextSecondary,
    outline = Ink,                   // bordes de rotulador
    error = MarkerRed,
    onError = Paper,
)
