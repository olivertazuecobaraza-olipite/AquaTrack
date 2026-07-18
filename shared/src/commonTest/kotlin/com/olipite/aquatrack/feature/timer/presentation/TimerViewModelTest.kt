package com.olipite.aquatrack.feature.timer.presentation

import app.cash.turbine.test
import com.olipite.aquatrack.core.common.TestDispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.FaseCronometro
import com.olipite.aquatrack.feature.timer.domain.usecase.GetReferenciaModalidad
import com.olipite.aquatrack.feature.timer.domain.usecase.GuardarMarcaCronometrada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val dispatchers = TestDispatcherProvider(dispatcher)
    private val timeSource = TestTimeSource()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        marcas: List<com.olipite.aquatrack.feature.times.domain.model.Marca> = emptyList(),
    ): TimerViewModel {
        val timesRepository = FakeTimesRepository(marcas)
        val sessionRepository = FakeSessionRepository(Session(userId = "u1"))
        return TimerViewModel(
            getReferenciaModalidad = GetReferenciaModalidad(sessionRepository, timesRepository),
            guardarMarcaCronometrada = GuardarMarcaCronometrada(
                sessionRepository,
                timesRepository,
                currentDateProvider = { LocalDate(2026, 7, 8) },
            ),
            dispatchers = dispatchers,
            timeSource = timeSource,
        )
    }

    @Test
    fun arranca_en_preparacion_con_libre_100m_y_sin_referencia() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            assertIs<TimerUiState.Loading>(awaitItem())
            val content = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.PREPARACION, content.fase)
            assertEquals(Estilo.LIBRE, content.modalidad.estilo)
            assertEquals(100, content.modalidad.distanciaMetros)
            assertEquals(null, content.personalBest)
            assertEquals(null, content.promedioModalidad)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun listo_para_nadar_pasa_a_listo_en_cero_sin_arrancar() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2) // Loading + Content inicial en PREPARACIÓN
            vm.onListoParaNadar()
            val content = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.LISTO, content.fase)
            assertEquals(Duration.ZERO, content.tiempoTotal)
            assertFalse(content.puedeGuardar)

            // El cronómetro no arranca solo: sin pulsar "Iniciar", avanzar el time source
            // no produce ningún tick.
            timeSource += 250.milliseconds
            dispatcher.scheduler.advanceTimeBy(40.milliseconds)
            dispatcher.scheduler.runCurrent()
            expectNoEvents()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun iniciar_cronometro_fuera_de_listo_no_hace_nada() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2) // Loading + Content inicial en PREPARACIÓN
            vm.onIniciarCronometro() // fase == PREPARACION: no-op
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun iniciar_cronometro_pasa_a_cronometrando_en_cero() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2) // Loading + Content inicial en PREPARACIÓN
            vm.onListoParaNadar()
            skipItems(1) // LISTO en cero
            vm.onIniciarCronometro()
            val content = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.CRONOMETRANDO, content.fase)
            assertEquals(Duration.ZERO, content.tiempoTotal)
            assertFalse(content.puedeGuardar)
            vm.onPausar() // detiene el "tick" infinito antes de cerrar el test (evita colgar runTest)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun el_tiempo_avanza_segun_el_time_source_no_el_reloj_real() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            skipItems(1) // LISTO en t=0
            vm.onIniciarCronometro()
            skipItems(1) // Cronometrando en t=0

            timeSource += 250.milliseconds
            dispatcher.scheduler.advanceTimeBy(40.milliseconds) // dispara el siguiente "tick"
            dispatcher.scheduler.runCurrent()

            val content = awaitItem() as TimerUiState.Content
            assertEquals(250.milliseconds, content.tiempoTotal)
            assertTrue(content.puedeGuardar)
            vm.onPausar()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun registrar_largo_cierra_el_parcial_sin_detener_el_principal() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            skipItems(1) // LISTO en t=0
            vm.onIniciarCronometro()
            skipItems(1) // Cronometrando en t=0

            timeSource += 100.milliseconds
            vm.onRegistrarLargo()
            val trasLargo = awaitItem() as TimerUiState.Content
            assertEquals(1, trasLargo.largos.size)
            assertEquals(100.milliseconds, trasLargo.largos[0].tiempo)
            assertEquals(Duration.ZERO, trasLargo.tiempoLargoActual) // reinicia el largo actual
            assertEquals(100.milliseconds, trasLargo.tiempoTotal) // el principal no se detiene

            timeSource += 50.milliseconds
            dispatcher.scheduler.advanceTimeBy(40.milliseconds)
            dispatcher.scheduler.runCurrent()
            val siguienteTick = awaitItem() as TimerUiState.Content
            assertEquals(150.milliseconds, siguienteTick.tiempoTotal)
            assertEquals(50.milliseconds, siguienteTick.tiempoLargoActual)
            vm.onPausar()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun pausar_congela_el_tiempo_y_reanudar_lo_continua() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            skipItems(1) // LISTO en t=0
            vm.onIniciarCronometro()
            skipItems(1) // Cronometrando en t=0

            timeSource += 300.milliseconds
            vm.onPausar()
            val pausado = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.PAUSADO, pausado.fase)
            assertEquals(300.milliseconds, pausado.tiempoTotal)

            // Avanzar el reloj mientras está pausado NO debe mover el tiempo mostrado.
            timeSource += 999.milliseconds

            vm.onReanudar()
            val reanudado = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.CRONOMETRANDO, reanudado.fase)
            assertEquals(300.milliseconds, reanudado.tiempoTotal)
            vm.onPausar()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun reiniciar_pide_confirmacion_y_solo_descarta_al_confirmar() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            skipItems(1) // LISTO en t=0
            vm.onIniciarCronometro()
            skipItems(1) // Cronometrando en t=0
            timeSource += 500.milliseconds
            vm.onRegistrarLargo()
            skipItems(1)

            vm.onReiniciarRequested()
            val dialogo = awaitItem() as TimerUiState.Content
            assertTrue(dialogo.showRestartConfirmation)
            assertEquals(500.milliseconds, dialogo.tiempoTotal) // cancelar no ha pasado aún: nada se descarta

            vm.onCancelarReiniciar()
            val cancelado = awaitItem() as TimerUiState.Content
            assertFalse(cancelado.showRestartConfirmation)
            assertEquals(500.milliseconds, cancelado.tiempoTotal) // sigue intacto

            vm.onReiniciarRequested()
            skipItems(1)
            vm.onConfirmarReiniciar()
            val reiniciado = awaitItem() as TimerUiState.Content
            assertFalse(reiniciado.showRestartConfirmation)
            // Reinicio vuelve a LISTO, parado: no arranca solo, hace falta "Iniciar" de nuevo.
            assertEquals(FaseCronometro.LISTO, reiniciado.fase)
            assertEquals(Duration.ZERO, reiniciado.tiempoTotal)
            assertEquals(0, reiniciado.largos.size)

            // Avanzar el time source sin pulsar "Iniciar" no debe producir ningún tick.
            timeSource += 250.milliseconds
            dispatcher.scheduler.advanceTimeBy(40.milliseconds)
            dispatcher.scheduler.runCurrent()
            expectNoEvents()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun guardar_sin_tiempo_no_hace_nada() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            val content = awaitItem() as TimerUiState.Content
            assertFalse(content.puedeGuardar)

            vm.onGuardar() // no debería emitir nada nuevo
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun guardar_con_tiempo_persiste_la_marca_y_vuelve_a_preparacion() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onListoParaNadar()
            skipItems(1) // LISTO en t=0
            vm.onIniciarCronometro()
            skipItems(1) // Cronometrando en t=0
            timeSource += 700.milliseconds

            vm.onGuardar()
            val confirmado = awaitItem() as TimerUiState.Content
            assertEquals(FaseCronometro.PREPARACION, confirmado.fase)
            assertEquals(Duration.ZERO, confirmado.tiempoTotal)
            assertTrue(confirmado.savedConfirmationVisible)
            assertEquals(700.milliseconds, confirmado.personalBest) // primera marca de Libre/100m: es su propio PB
            cancelAndIgnoreRemainingEvents()
        }
    }
}
