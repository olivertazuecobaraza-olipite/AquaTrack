package com.olipite.aquatrack.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Escala de espaciado de `design/DESIGN.md` §4 (base 1rem = 16dp).
 *
 * --space-1: 0.5rem = 8dp · --space-2: 1rem = 16dp · --space-3: 1.5rem = 24dp · --space-4: 2.5rem = 40dp
 */
@Immutable
data class Spacing(
    val s1: Dp = 8.dp,
    val s2: Dp = 16.dp,
    val s3: Dp = 24.dp,
    val s4: Dp = 40.dp,
)

/** CompositionLocal con el espaciado; se provee en [AquaTrackTheme]. */
internal val LocalSpacing = staticCompositionLocalOf { Spacing() }
