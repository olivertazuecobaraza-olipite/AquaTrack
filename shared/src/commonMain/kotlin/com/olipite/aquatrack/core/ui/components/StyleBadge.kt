package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.estilo_braza
import aquatrack.shared.generated.resources.estilo_espalda
import aquatrack.shared.generated.resources.estilo_estilos
import aquatrack.shared.generated.resources.estilo_libre
import aquatrack.shared.generated.resources.estilo_mariposa
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import org.jetbrains.compose.resources.stringResource

/**
 * Color de rotulador fijo por estilo (ficha `common_badge_estilo`: fuente ÚNICA del mapeo
 * estilo→color). El rojo (`markerRed`) queda RESERVADO al Personal Best (decisión de color de
 * my_times §4), por eso no se asigna a ningún estilo; `ESTILOS` usa el tono de acento oscuro.
 */
@Composable
fun estiloMarkerColor(estilo: Estilo): Color {
    val colors = AquaTrackTheme.colors
    return when (estilo) {
        Estilo.LIBRE -> colors.markerBlue
        Estilo.ESPALDA -> colors.markerGreen
        Estilo.BRAZA -> colors.markerPurple
        Estilo.MARIPOSA -> colors.markerYellow
        Estilo.ESTILOS -> colors.accentHover
    }
}

/** Etiqueta legible del estilo (vía Compose Resources, preparada para i18n). */
@Composable
fun estiloLabel(estilo: Estilo): String = stringResource(
    when (estilo) {
        Estilo.LIBRE -> Res.string.estilo_libre
        Estilo.ESPALDA -> Res.string.estilo_espalda
        Estilo.BRAZA -> Res.string.estilo_braza
        Estilo.MARIPOSA -> Res.string.estilo_mariposa
        Estilo.ESTILOS -> Res.string.estilo_estilos
    },
)

/**
 * Badge de estilo (ficha `common_badge_estilo`): píldora tipo sticker con el nombre del estilo en
 * fuente hand, tinte "acuarela" (baja opacidad) de un color de rotulador y borde de tinta.
 *
 * El [tint] lo decide quien lo usa: en la tarjeta de sesión coincide con el color semántico del
 * tiempo (rojo si es Personal Best; si no, el color por estilo). Por defecto usa el color por
 * estilo. Componente stateless (etiqueta, sin interacción).
 */
@Composable
fun StyleBadge(
    estilo: Estilo,
    modifier: Modifier = Modifier,
    tint: Color = estiloMarkerColor(estilo),
) {
    Badge(text = estiloLabel(estilo), tint = tint, modifier = modifier)
}

/**
 * Badge de texto genérico (ficha `common_badge_estilo`, "variante rol"):
 * misma píldora tipo sticker (fuente hand, tinte acuarela, borde de tinta),
 * sin acoplarse a [Estilo]. Usado por [StyleBadge] y por el badge de rol de
 * `comp_tarjeta_perfil` (profile).
 */
@Composable
fun Badge(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val shape = AquaTrackTheme.shapes.doodle
    Text(
        text = text,
        style = AquaTrackTheme.doodleType.handAccentSmall,
        color = AquaTrackTheme.colors.ink,
        modifier = modifier
            .doodleTilt(DoodleDefaults.tiltMedium)
            .background(tint.copy(alpha = TINT_ALPHA), shape)
            .doodleBorder(shape)
            .padding(
                horizontal = AquaTrackTheme.spacing.s2,
                vertical = DoodleDefaults.badgeVerticalPadding,
            ),
    )
}

/** Opacidad del tinte "acuarela" del fondo del badge (DESIGN.md §6, baja opacidad). */
private const val TINT_ALPHA = 0.18f
