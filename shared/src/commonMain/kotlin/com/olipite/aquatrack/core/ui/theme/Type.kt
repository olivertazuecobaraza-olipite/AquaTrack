package com.olipite.aquatrack.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.caveat_bold
import aquatrack.shared.generated.resources.caveat_regular
import aquatrack.shared.generated.resources.nunito_bold
import aquatrack.shared.generated.resources.nunito_regular
import aquatrack.shared.generated.resources.nunito_semibold
import aquatrack.shared.generated.resources.permanent_marker_regular
import org.jetbrains.compose.resources.Font

/**
 * Tipografía de `design/DESIGN.md` §3, materializada con Compose Resources (fuentes reales en
 * `commonMain/composeResources/font/`, licencias OFL/Apache):
 * - `hand`   → Caveat (hand-lettering, SOLO acentos; nunca párrafos, DESIGN.md §3).
 * - `base`   → Nunito (cuerpo legible).
 * - `marker` → Permanent Marker (titulares de impacto, uso puntual).
 *
 * Las familias se construyen en contexto @Composable porque `Font(...)` de Compose Resources
 * es una función composable.
 */
@Composable
internal fun handFamily(): FontFamily = FontFamily(
    Font(Res.font.caveat_regular, FontWeight.Normal),
    Font(Res.font.caveat_bold, FontWeight.Bold),
)

@Composable
internal fun baseFamily(): FontFamily = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
)

@Composable
internal fun markerFamily(): FontFamily = FontFamily(
    Font(Res.font.permanent_marker_regular, FontWeight.Normal),
)

/**
 * Escala de tamaños de DESIGN.md §3 (base 1rem = 16sp). El interlineado de cuerpo aplica
 * `--line-height-base: 1.6` (17sp * 1.6 ≈ 27sp).
 */
private val SizeSm = 15.sp   // --font-size-sm:   0.9375rem
private val SizeBase = 17.sp // --font-size-base: 1.0625rem
private val SizeLg = 24.sp   // --font-size-lg:   1.5rem
private val SizeXl = 36.sp   // --font-size-xl:   2.25rem
private val SizeXxl = 48.sp  // --font-size-2xl:  3rem

/**
 * [Typography] de Material 3 con la fuente `base` (Nunito) para cuerpo/etiquetas y `marker`
 * (Permanent Marker) para los display de titular. Los acentos hand-lettering viven en
 * [DoodleTypography] (M3 no tiene un "slot" para ellos).
 */
@Composable
internal fun aquaTrackTypography(): Typography {
    val base = baseFamily()
    val marker = markerFamily()
    return Typography(
        displayLarge = TextStyle(fontFamily = marker, fontWeight = FontWeight.Normal, fontSize = SizeXxl, lineHeight = 52.sp),
        displayMedium = TextStyle(fontFamily = marker, fontWeight = FontWeight.Normal, fontSize = SizeXl, lineHeight = 40.sp),
        headlineLarge = TextStyle(fontFamily = base, fontWeight = FontWeight.Bold, fontSize = SizeLg, lineHeight = 30.sp),
        titleLarge = TextStyle(fontFamily = base, fontWeight = FontWeight.Bold, fontSize = SizeLg, lineHeight = 30.sp),
        titleMedium = TextStyle(fontFamily = base, fontWeight = FontWeight.SemiBold, fontSize = SizeBase, lineHeight = 24.sp),
        bodyLarge = TextStyle(fontFamily = base, fontWeight = FontWeight.Normal, fontSize = SizeBase, lineHeight = 27.sp),
        bodyMedium = TextStyle(fontFamily = base, fontWeight = FontWeight.Normal, fontSize = SizeSm, lineHeight = 24.sp),
        labelLarge = TextStyle(fontFamily = base, fontWeight = FontWeight.SemiBold, fontSize = SizeBase, lineHeight = 22.sp),
        labelMedium = TextStyle(fontFamily = base, fontWeight = FontWeight.SemiBold, fontSize = SizeSm, lineHeight = 20.sp),
    )
}

/**
 * Estilos de acento que Material 3 no cubre: titulares tipo rotulador (Permanent Marker) y
 * detalle hand-lettering (Caveat). Se exponen vía [LocalDoodleTypography].
 */
@Immutable
data class DoodleTypography(
    val pageTitle: TextStyle,      // rótulo de sección (marker, xl)
    val pageTitleLarge: TextStyle, // titular de máximo impacto (marker, 2xl)
    val sectionTitle: TextStyle,   // rótulo de sección con subrayado a mano (marker, lg)
    val handAccentLarge: TextStyle, // valor "hero" hand-lettering (Caveat, 2xl: display del cronómetro)
    val handAccent: TextStyle,     // nota/acento hand-lettering (Caveat, lg)
    val handAccentSmall: TextStyle, // acento hand-lettering pequeño (Caveat, base)
)

@Composable
internal fun aquaTrackDoodleTypography(): DoodleTypography {
    val hand = handFamily()
    val marker = markerFamily()
    return DoodleTypography(
        pageTitle = TextStyle(fontFamily = marker, fontWeight = FontWeight.Normal, fontSize = SizeXl, lineHeight = 40.sp),
        pageTitleLarge = TextStyle(fontFamily = marker, fontWeight = FontWeight.Normal, fontSize = SizeXxl, lineHeight = 52.sp),
        sectionTitle = TextStyle(fontFamily = marker, fontWeight = FontWeight.Normal, fontSize = SizeLg, lineHeight = 30.sp),
        handAccentLarge = TextStyle(fontFamily = hand, fontWeight = FontWeight.Normal, fontSize = SizeXxl, lineHeight = 56.sp),
        handAccent = TextStyle(fontFamily = hand, fontWeight = FontWeight.Normal, fontSize = SizeLg, lineHeight = 28.sp),
        handAccentSmall = TextStyle(fontFamily = hand, fontWeight = FontWeight.Normal, fontSize = SizeBase, lineHeight = 22.sp),
    )
}

/** CompositionLocal con los estilos de acento doodle; se provee en [AquaTrackTheme]. */
internal val LocalDoodleTypography = staticCompositionLocalOf<DoodleTypography> {
    error("DoodleTypography no provisto: envuelve la UI en AquaTrackTheme { }")
}
