package com.olipite.aquatrack.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder

/** Un valor [T] con su etiqueta ya resuelta (i18n vía Compose Resources la resuelve el llamador). */
data class DropdownOption<T>(val value: T, val label: String)

/**
 * Selector desplegable común (ficha `common_selector_desplegable`): píldora con
 * el valor actual + chevron; al pulsar despliega un menú con las opciones, la
 * activa resaltada con un tinte de acento. No ofrece "Todos": las opciones las
 * decide el llamador (p. ej. timer nunca incluye esa opción, spec §4).
 */
@Composable
fun <T> DropdownSelector(
    selected: DropdownOption<T>,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = AquaTrackTheme.shapes.pill
    val spacing = AquaTrackTheme.spacing

    Row(
        modifier = modifier
            .background(AquaTrackTheme.colors.background, shape)
            .doodleBorder(shape)
            .clickable { expanded = true }
            .padding(horizontal = spacing.s2, vertical = DoodleDefaults.badgeVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = selected.label,
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = AquaTrackTheme.colors.ink,
        )
        Text(
            text = if (expanded) "▴" else "▾",
            style = AquaTrackTheme.doodleType.handAccentSmall,
            color = AquaTrackTheme.colors.ink,
        )
    }

    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        options.forEach { option ->
            val isActive = option.value == selected.value
            DropdownMenuItem(
                text = { Text(text = option.label) },
                onClick = {
                    expanded = false
                    onSelect(option.value)
                },
                modifier = if (isActive) {
                    Modifier.background(AquaTrackTheme.colors.accent.copy(alpha = ActiveTintAlpha))
                } else {
                    Modifier
                },
            )
        }
    }
}

/** Opacidad del tinte de acento sobre la opción activa del menú. */
private const val ActiveTintAlpha = 0.15f
