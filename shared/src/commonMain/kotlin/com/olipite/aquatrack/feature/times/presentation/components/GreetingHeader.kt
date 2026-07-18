package com.olipite.aquatrack.feature.times.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.my_times_greeting
import aquatrack.shared.generated.resources.my_times_team
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Encabezado de saludo (ficha `comp_encabezado_saludo`): "Hola, {nombre}! 👋" en fuente marker y,
 * si el usuario tiene equipo, la línea "Equipo: {equipo}" en secundario. Si [equipo] es null la
 * segunda línea NO se renderiza (caso invitado). Stateless.
 */
@Composable
fun GreetingHeader(
    nombreUsuario: String,
    equipo: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1),
    ) {
        Text(
            text = stringResource(Res.string.my_times_greeting, nombreUsuario),
            style = AquaTrackTheme.doodleType.pageTitle,
            color = AquaTrackTheme.colors.ink,
        )
        if (equipo != null) {
            Text(
                text = stringResource(Res.string.my_times_team, equipo),
                style = MaterialTheme.typography.bodyLarge,
                color = AquaTrackTheme.colors.textSecondary,
            )
        }
    }
}
