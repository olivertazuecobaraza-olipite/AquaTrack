package com.olipite.aquatrack.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Punto ÚNICO de theming de AquaTrack: envuelve [MaterialTheme] con la paleta, tipografía y
 * formas de `design/DESIGN.md`, y provee los CompositionLocal de tokens que M3 no cubre
 * (colores doodle, espaciado, formas doodle, tipografía de acento).
 *
 * Toda la UI debe colgar de este composable. En Fase 0.7 se invocará desde `MainActivity`
 * (Android) y el `MainViewController` (iOS) envolviendo `AquaTrackScaffold`.
 */
@Composable
fun AquaTrackTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalDoodleColors provides LightDoodleColors,
        LocalSpacing provides Spacing(),
        LocalDoodleShapes provides DoodleShapes(),
        LocalDoodleTypography provides aquaTrackDoodleTypography(),
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = aquaTrackTypography(),
            shapes = AquaTrackMaterialShapes,
            content = content,
        )
    }
}

/**
 * Accesores ergonómicos a los tokens doodle, al estilo de `MaterialTheme.colorScheme`.
 * Uso: `AquaTrackTheme.colors.accent`, `AquaTrackTheme.spacing.s2`, `AquaTrackTheme.shapes.doodle`.
 */
object AquaTrackTheme {
    val colors: DoodleColors
        @Composable @ReadOnlyComposable get() = LocalDoodleColors.current

    val spacing: Spacing
        @Composable @ReadOnlyComposable get() = LocalSpacing.current

    val shapes: DoodleShapes
        @Composable @ReadOnlyComposable get() = LocalDoodleShapes.current

    val doodleType: DoodleTypography
        @Composable @ReadOnlyComposable get() = LocalDoodleTypography.current
}
