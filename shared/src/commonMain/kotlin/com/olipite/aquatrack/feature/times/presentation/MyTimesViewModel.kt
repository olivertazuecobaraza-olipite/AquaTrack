package com.olipite.aquatrack.feature.times.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.times.domain.model.MyTimesDashboard
import com.olipite.aquatrack.feature.times.domain.usecase.DeleteMarca
import com.olipite.aquatrack.feature.times.domain.usecase.GetMyTimesDashboard
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla Mis Tiempos (MVVM + UDF, rules.md §3.1). Expone un
 * único [StateFlow] de [MyTimesUiState] inmutable, derivado del caso de uso
 * reactivo [GetMyTimesDashboard]. No contiene lógica de negocio: solo traduce el
 * modelo de dominio a estado de UI y gestiona el reintento.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MyTimesViewModel(
    getMyTimesDashboard: GetMyTimesDashboard,
    private val deleteMarca: DeleteMarca,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    // Cada incremento re-suscribe el flujo de dashboard (reintento tras error).
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<MyTimesUiState> = retryTrigger
        .flatMapLatest {
            getMyTimesDashboard()
                .map(::toUiState)
                .catch { emit(MyTimesUiState.Error) }
        }
        .flowOn(dispatchers.default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MyTimesUiState.Loading,
        )

    /** Reintenta la carga tras un [MyTimesUiState.Error] re-suscribiendo el flujo. */
    fun onRetry() {
        retryTrigger.value += 1
    }

    /**
     * Elimina la marca [id] (swipe-to-delete, tras confirmar). No hace falta
     * actualizar `uiState` a mano: [observeMarcas][com.olipite.aquatrack.feature.times.domain.usecase.ObserveMarcas]
     * es reactivo, así que el borrado en BD reemite el dashboard sin ella.
     */
    fun onEliminarMarca(id: String) {
        viewModelScope.launch(dispatchers.main) {
            deleteMarca(id)
        }
    }

    private fun toUiState(dashboard: MyTimesDashboard): MyTimesUiState =
        if (dashboard.sesionesRecientes.isEmpty()) {
            MyTimesUiState.Empty(dashboard.nombreUsuario, dashboard.equipo)
        } else {
            MyTimesUiState.Content(
                nombreUsuario = dashboard.nombreUsuario,
                equipo = dashboard.equipo,
                kpis = dashboard.kpis,
                sesionesRecientes = dashboard.sesionesRecientes,
            )
        }

    private companion object {
        /** Mantiene el flujo activo un momento tras perder suscriptores (rotación). */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
