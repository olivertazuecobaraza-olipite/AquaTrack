package com.olipite.aquatrack.feature.timer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.timer_saved_confirmation
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import org.jetbrains.compose.resources.stringResource

/**
 * Banner transitorio de confirmación tras Guardar (docs/03_timer §4, flujo
 * H→I "Confirmación + volver a PREPARACIÓN"). El `ViewModel` lo oculta solo
 * tras un tiempo fijo; este componente solo pinta, no gestiona su visibilidad.
 */
@Composable
fun SavedConfirmationBanner(modifier: Modifier = Modifier) {
    val shape = AquaTrackTheme.shapes.doodle
    Text(
        text = stringResource(Res.string.timer_saved_confirmation),
        style = AquaTrackTheme.doodleType.handAccent,
        color = AquaTrackTheme.colors.success,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(AquaTrackTheme.colors.success.copy(alpha = 0.12f), shape)
            .doodleBorder(shape, color = AquaTrackTheme.colors.success)
            .padding(AquaTrackTheme.spacing.s2),
    )
}
