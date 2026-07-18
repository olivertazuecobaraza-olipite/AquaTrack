package com.olipite.aquatrack.feature.stats.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.stats.domain.model.FiltroEstadisticas
import com.olipite.aquatrack.feature.stats.domain.usecase.CalcularEstadisticas
import com.olipite.aquatrack.feature.stats.domain.usecase.ObserveMarcasDeSesion
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel de Mis Estadísticas (MVVM + UDF, rules.md §3.1). Combina el flujo
 * reactivo de marcas (con reintento) con el filtro local (estado de UI, no de
 * dominio) para que cualquier cambio de filtro recalcule **a la vez** serie y
 * KPIs (criterio de aceptación §7.3), sin volver a suscribirse a la BD.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MyStatsViewModel(
    observeMarcasDeSesion: ObserveMarcasDeSesion,
    private val calcularEstadisticas: CalcularEstadisticas,
    dispatchers: DispatcherProvider,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val filtro = MutableStateFlow(FiltroEstadisticas())

    private val marcasFlow = retryTrigger.flatMapLatest { observeMarcasDeSesion() }

    val uiState: StateFlow<MyStatsUiState> = combine(marcasFlow, filtro, ::toUiState)
        .catch { emit(MyStatsUiState.Error) }
        .flowOn(dispatchers.default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MyStatsUiState.Loading,
        )

    /** Cambia el filtro de Distancia (`null` = Todos, spec §4). */
    fun onCambiarFiltroDistancia(distanciaMetros: Int?) {
        filtro.value = filtro.value.copy(distanciaMetros = distanciaMetros)
    }

    /** Cambia el filtro de Estilo (`null` = Todos, spec §4). */
    fun onCambiarFiltroEstilo(estilo: Estilo?) {
        filtro.value = filtro.value.copy(estilo = estilo)
    }

    /** Reintenta la carga tras un [MyStatsUiState.Error] re-suscribiendo el flujo. */
    fun onRetry() {
        retryTrigger.value += 1
    }

    private fun toUiState(marcas: List<Marca>, filtroActual: FiltroEstadisticas): MyStatsUiState =
        if (marcas.isEmpty()) {
            MyStatsUiState.Empty
        } else {
            val dashboard = calcularEstadisticas(marcas, filtroActual)
            MyStatsUiState.Content(
                filtro = filtroActual,
                distanciasDisponibles = dashboard.distanciasDisponibles,
                serie = dashboard.serie,
                resumen = dashboard.resumen,
            )
        }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
