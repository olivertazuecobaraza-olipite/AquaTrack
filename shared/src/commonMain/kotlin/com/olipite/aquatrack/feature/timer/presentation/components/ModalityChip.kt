package com.olipite.aquatrack.feature.timer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.timer_modality_chip
import aquatrack.shared.generated.resources.timer_modality_chip_emoji
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleTilt
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import org.jetbrains.compose.resources.stringResource

/**
 * Chip de modalidad (ficha `comp_chip_modalidad`): píldora centrada que recuerda
 * la modalidad fijada durante el nado (`🏊 Libre · 100m`). Sin interacción: para
 * cambiar de modalidad hay que volver a PREPARACIÓN.
 */
@Composable
fun ModalityChip(
    estilo: Estilo,
    distanciaMetros: Int,
    modifier: Modifier = Modifier,
) {
    val shape = AquaTrackTheme.shapes.doodle
    Row(
        modifier = modifier
            .doodleTilt(DoodleDefaults.tiltMedium)
            .background(AquaTrackTheme.colors.markerYellow.copy(alpha = TintAlpha), shape)
            .doodleBorder(shape)
            .padding(horizontal = AquaTrackTheme.spacing.s2, vertical = DoodleDefaults.badgeVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(Res.string.timer_modality_chip_emoji), style = AquaTrackTheme.doodleType.handAccent)
        Text(
            text = stringResource(Res.string.timer_modality_chip, estiloLabel(estilo), distanciaMetros),
            style = AquaTrackTheme.doodleType.handAccent,
            color = AquaTrackTheme.colors.ink,
        )
    }
}

/** Tinte "acuarela" del fondo del chip (ficha: baja opacidad). */
private const val TintAlpha = 0.25f
