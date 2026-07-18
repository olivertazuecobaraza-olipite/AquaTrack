package com.olipite.aquatrack.feature.timer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.FaseCronometro
import com.olipite.aquatrack.feature.timer.domain.model.LargoParcial
import com.olipite.aquatrack.feature.timer.domain.model.SeleccionModalidad
import com.olipite.aquatrack.feature.timer.domain.usecase.GetReferenciaModalidad
import com.olipite.aquatrack.feature.timer.domain.usecase.GuardarMarcaCronometrada
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * ViewModel del cronómetro (docs/03_timer). Motor de tiempo propio (no delega en
 * `Dispatchers`/relojes de plataforma directamente): usa un [TimeSource] inyectable
 * para que los tests controlen el avance del tiempo de forma determinista
 * (`kotlin.time.TestTimeSource`), igual que [DispatcherProvider] con los hilos.
 *
 * Todas las mutaciones del estado interno (los `var` de abajo) ocurren en
 * coroutines lanzadas con `dispatchers.main` (o de forma síncrona desde el
 * propio hilo de UI que invoca los `on*`), nunca desde `default`/`io`: evita
 * carreras entre el bucle de "tick" y las acciones del usuario sin necesitar un
 * `Mutex`. Las llamadas a `data` (SQLDelight) siguen despachando su propio I/O
 * internamente (`withContext(dispatchers.io)`), y la continuación vuelve a
 * `main` como de costumbre en corrutinas estructuradas.
 */
class TimerViewModel(
    private val getReferenciaModalidad: GetReferenciaModalidad,
    private val guardarMarcaCronometrada: GuardarMarcaCronometrada,
    private val dispatchers: DispatcherProvider,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TimerUiState>(TimerUiState.Loading)
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var fase: FaseCronometro = FaseCronometro.PREPARACION
    private var modalidad: SeleccionModalidad = SeleccionModalidad()
    private var totalAccumulated: Duration = Duration.ZERO
    private var lapStartTotal: Duration = Duration.ZERO
    private var largos: List<LargoParcial> = emptyList()
    private var runningMark: TimeMark? = null
    private var showRestartConfirmation: Boolean = false
    private var savedConfirmationVisible: Boolean = false
    private var personalBest: Duration? = null
    private var promedioModalidad: Duration? = null

    private var tickerJob: Job? = null
    private var confirmationHideJob: Job? = null

    init {
        viewModelScope.launch(dispatchers.main) {
            refreshReferencia()
            emitContent()
        }
    }

    /** Cambia el estilo de la modalidad (solo en PREPARACIÓN, spec §4). */
    fun onSeleccionarEstilo(estilo: Estilo) {
        if (fase != FaseCronometro.PREPARACION) return
        modalidad = modalidad.copy(estilo = estilo)
        emitContent()
        viewModelScope.launch(dispatchers.main) {
            refreshReferencia()
            emitContent()
        }
    }

    /** Cambia la distancia de la modalidad (solo en PREPARACIÓN, spec §4). */
    fun onSeleccionarDistancia(distanciaMetros: Int) {
        if (fase != FaseCronometro.PREPARACION) return
        modalidad = modalidad.copy(distanciaMetros = distanciaMetros)
        emitContent()
        viewModelScope.launch(dispatchers.main) {
            refreshReferencia()
            emitContent()
        }
    }

    /** "Listo para nadar": muestra el cronómetro en t=0, parado (spec §4). */
    fun onListoParaNadar() {
        if (fase != FaseCronometro.PREPARACION) return
        fase = FaseCronometro.LISTO
        totalAccumulated = Duration.ZERO
        lapStartTotal = Duration.ZERO
        largos = emptyList()
        emitContent()
    }

    /** "Iniciar": arranca el cronómetro en t=0 (spec §4). */
    fun onIniciarCronometro() {
        if (fase != FaseCronometro.LISTO) return
        fase = FaseCronometro.CRONOMETRANDO
        runningMark = timeSource.markNow()
        startTicking()
        emitContent()
    }

    /** Cierra el largo actual y reinicia su contador, sin detener el principal. */
    fun onRegistrarLargo() {
        if (fase != FaseCronometro.CRONOMETRANDO) return
        val total = currentTiempoTotal()
        largos = largos + LargoParcial(indice = largos.size + 1, tiempo = total - lapStartTotal)
        lapStartTotal = total
        emitContent()
    }

    /** Detiene ambos contadores (spec §4). */
    fun onPausar() {
        if (fase != FaseCronometro.CRONOMETRANDO) return
        totalAccumulated = currentTiempoTotal()
        runningMark = null
        stopTicking()
        fase = FaseCronometro.PAUSADO
        emitContent()
    }

    /** Reanuda ambos contadores desde donde estaban (spec §4). */
    fun onReanudar() {
        if (fase != FaseCronometro.PAUSADO) return
        runningMark = timeSource.markNow()
        fase = FaseCronometro.CRONOMETRANDO
        startTicking()
        emitContent()
    }

    /** Pide confirmación antes de reiniciar (decisión 2026-07-08, spec §6). */
    fun onReiniciarRequested() {
        if (fase == FaseCronometro.PREPARACION) return
        showRestartConfirmation = true
        emitContent()
    }

    /** Cierra el diálogo sin descartar el tiempo. */
    fun onCancelarReiniciar() {
        showRestartConfirmation = false
        emitContent()
    }

    /** Confirma el reinicio: descarta tiempo/parciales y vuelve a t=0, parado (hace falta "Iniciar" de nuevo). */
    fun onConfirmarReiniciar() {
        showRestartConfirmation = false
        totalAccumulated = Duration.ZERO
        lapStartTotal = Duration.ZERO
        largos = emptyList()
        runningMark = null
        stopTicking()
        fase = FaseCronometro.LISTO
        emitContent()
    }

    /** Guarda la marca si hay tiempo > 0 y vuelve a PREPARACIÓN (spec §4/§5). */
    fun onGuardar() {
        if (fase == FaseCronometro.PREPARACION) return
        val total = currentTiempoTotal()
        if (total <= Duration.ZERO) return
        stopTicking()
        viewModelScope.launch(dispatchers.main) {
            runCatching { guardarMarcaCronometrada(modalidad, total) }
                .onSuccess {
                    fase = FaseCronometro.PREPARACION
                    totalAccumulated = Duration.ZERO
                    lapStartTotal = Duration.ZERO
                    largos = emptyList()
                    runningMark = null
                    savedConfirmationVisible = true
                    refreshReferencia() // el PB pudo cambiar con la marca recién guardada.
                    emitContent()
                    scheduleHideSavedConfirmation()
                }
                .onFailure {
                    // Persistencia fallida (rara en SQLite local): no se pierde el tiempo
                    // medido, se reanuda el cronometraje para poder reintentar Guardar.
                    runningMark = timeSource.markNow()
                    startTicking()
                    emitContent()
                }
        }
    }

    override fun onCleared() {
        stopTicking()
        confirmationHideJob?.cancel()
    }

    private fun currentTiempoTotal(): Duration = totalAccumulated + (runningMark?.elapsedNow() ?: Duration.ZERO)

    private suspend fun refreshReferencia() {
        val referencia = getReferenciaModalidad(modalidad)
        personalBest = referencia.personalBest
        promedioModalidad = referencia.promedio
    }

    private fun emitContent() {
        val total = currentTiempoTotal()
        _uiState.value = TimerUiState.Content(
            fase = fase,
            modalidad = modalidad,
            tiempoTotal = total,
            tiempoLargoActual = total - lapStartTotal,
            largos = largos,
            largosObjetivo = modalidad.largosObjetivo(),
            personalBest = personalBest,
            promedioModalidad = promedioModalidad,
            puedeGuardar = total > Duration.ZERO,
            showRestartConfirmation = showRestartConfirmation,
            savedConfirmationVisible = savedConfirmationVisible,
        )
    }

    private fun scheduleHideSavedConfirmation() {
        confirmationHideJob?.cancel()
        confirmationHideJob = viewModelScope.launch(dispatchers.main) {
            delay(SAVED_CONFIRMATION_DURATION)
            savedConfirmationVisible = false
            emitContent()
        }
    }

    private fun startTicking() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch(dispatchers.main) {
            while (isActive) {
                delay(TICK_INTERVAL)
                emitContent()
            }
        }
    }

    private fun stopTicking() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private companion object {
        /** Cadencia de refresco del display (suficiente para centésimas fluidas). */
        val TICK_INTERVAL = 30.milliseconds

        /** Duración de la confirmación de guardado antes de ocultarse sola. */
        val SAVED_CONFIRMATION_DURATION = 2.seconds
    }
}
