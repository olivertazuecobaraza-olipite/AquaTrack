package com.olipite.aquatrack.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme

/**
 * Fila de ajuste (ficha `comp_fila_ajuste`): etiqueta a la izquierda, control
 * intercambiable a la derecha ([ToggleSwitch] o `DropdownSelector`). Sin
 * fondo/borde propio: hereda el de la [CollapsibleSection] que la contiene.
 */
@Composable
fun SettingsRow(
    label: String,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = AquaTrackTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        control()
    }
}
