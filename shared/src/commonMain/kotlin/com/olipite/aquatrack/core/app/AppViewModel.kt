package com.olipite.aquatrack.core.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.usecase.GetOrCreateGuestSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de arranque de la app. La UI raíz muestra un indicador mientras está
 * [Loading] y el contenido cuando pasa a [Ready].
 */
sealed interface BootstrapUiState {
    data object Loading : BootstrapUiState
    data object Ready : BootstrapUiState
}

/**
 * ViewModel de arranque (bootstrap). Garantiza la sesión invitado local al
 * iniciar (idempotente) y expone cuándo la app está lista, sin meter lógica de
 * negocio en ningún composable (rules.md §3.2). Ver spec docs/00_auth.
 */
class AppViewModel(
    private val getOrCreateGuestSession: GetOrCreateGuestSession,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<BootstrapUiState>(BootstrapUiState.Loading)
    val uiState: StateFlow<BootstrapUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(dispatchers.io) {
            // Idempotente: reutiliza el userId persistido o crea uno la 1ª vez.
            getOrCreateGuestSession()
            _uiState.value = BootstrapUiState.Ready
        }
    }
}
