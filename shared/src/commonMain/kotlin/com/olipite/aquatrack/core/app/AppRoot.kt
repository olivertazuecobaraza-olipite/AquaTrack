package com.olipite.aquatrack.core.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.olipite.aquatrack.core.navigation.AquaTrackScaffold
import com.olipite.aquatrack.core.ui.theme.notebookBackground
import org.koin.compose.viewmodel.koinViewModel

/**
 * Composable raíz de AquaTrack. Observa el [AppViewModel] de arranque y, cuando
 * la sesión local está garantizada, muestra [AquaTrackScaffold] (home = Times).
 * Mientras arranca muestra un indicador de carga mínimo.
 *
 * Debe colgar de `AquaTrackTheme` en cada entry point. No contiene lógica de
 * negocio: solo observa estado (rules.md §3).
 */
@Composable
fun AppRoot(viewModel: AppViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (state) {
        BootstrapUiState.Loading -> BootstrapLoading()
        BootstrapUiState.Ready -> AquaTrackScaffold()
    }
}

@Composable
private fun BootstrapLoading() {
    Box(
        modifier = Modifier.fillMaxSize().notebookBackground(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
