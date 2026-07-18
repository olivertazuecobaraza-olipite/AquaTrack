package com.olipite.aquatrack.core.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Formas de `design/DESIGN.md` §5.
 *
 * --radius-sm: 8px · --radius-md: 16px
 *
 * ### Aproximación de `--radius-doodle`
 * DESIGN.md define el radio "dibujado a mano" con la sintaxis CSS de 8 valores
 * `12px 18px 14px 20px / 16px 12px 20px 14px`, que asigna un radio **elíptico** (horizontal `/`
 * vertical distintos) a cada esquina. Compose [RoundedCornerShape] solo admite **un** radio
 * (circular) por esquina, no radios elípticos. Se aproxima cada esquina con la **media** de su
 * par horizontal/vertical, conservando la asimetría entre esquinas que da la sensación "a mano":
 *
 * | Esquina      | h  | v  | media (usada) |
 * |--------------|----|----|---------------|
 * | topStart     | 12 | 16 | 14dp          |
 * | topEnd       | 18 | 12 | 15dp          |
 * | bottomEnd    | 14 | 20 | 17dp          |
 * | bottomStart  | 20 | 14 | 17dp          |
 *
 * `doodleAlt` es una segunda variante con las esquinas permutadas: DESIGN.md §9 pide **variar**
 * ligeramente el radio entre elementos similares para que no parezca "irregular de forma idéntica".
 */
@Immutable
data class DoodleShapes(
    val small: CornerBasedShape = RoundedCornerShape(8.dp),   // --radius-sm
    val medium: CornerBasedShape = RoundedCornerShape(16.dp), // --radius-md
    val doodle: CornerBasedShape = RoundedCornerShape(
        topStart = 14.dp, topEnd = 15.dp, bottomEnd = 17.dp, bottomStart = 17.dp,
    ),
    val doodleAlt: CornerBasedShape = RoundedCornerShape(
        topStart = 18.dp, topEnd = 13.dp, bottomEnd = 20.dp, bottomStart = 12.dp,
    ),
    val pill: CornerBasedShape = RoundedCornerShape(percent = 50),
)

/** CompositionLocal con las formas doodle; se provee en [AquaTrackTheme]. */
internal val LocalDoodleShapes = staticCompositionLocalOf { DoodleShapes() }

/** Mapeo a [Shapes] de Material 3 para que los componentes M3 hereden el radio doodle. */
internal val AquaTrackMaterialShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(
        topStart = 14.dp, topEnd = 15.dp, bottomEnd = 17.dp, bottomStart = 17.dp,
    ),
)
