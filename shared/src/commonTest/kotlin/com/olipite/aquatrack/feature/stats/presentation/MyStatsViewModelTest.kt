package com.olipite.aquatrack.feature.stats.presentation

import app.cash.turbine.test
import com.olipite.aquatrack.core.common.TestDispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.stats.domain.usecase.CalcularEstadisticas
import com.olipite.aquatrack.feature.stats.domain.usecase.ObserveMarcasDeSesion
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyStatsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private fun viewModel(marcas: List<com.olipite.aquatrack.feature.times.domain.model.Marca> = emptyList()): MyStatsViewModel {
        val sessionRepository = FakeSessionRepository(Session(userId = "u1"))
        val timesRepository = FakeTimesRepository(marcas)
        return MyStatsViewModel(
            observeMarcasDeSesion = ObserveMarcasDeSesion(sessionRepository, timesRepository),
            calcularEstadisticas = CalcularEstadisticas(),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
    }

    @Test
    fun sin_marcas_emite_empty() = runTest(dispatcher) {
        viewModel().uiState.test {
            assertIs<MyStatsUiState.Loading>(awaitItem())
            assertIs<MyStatsUiState.Empty>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun con_marcas_emite_content_con_filtro_todos_por_defecto() = runTest(dispatcher) {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, dist = 100, segundos = 70),
            marca("b", Estilo.ESPALDA, dist = 50, segundos = 40),
        )

        viewModel(marcas).uiState.test {
            assertIs<MyStatsUiState.Loading>(awaitItem())
            val content = awaitItem() as MyStatsUiState.Content
            assertEquals(null, content.filtro.distanciaMetros)
            assertEquals(null, content.filtro.estilo)
            assertEquals(2, content.serie.size)
            assertEquals(listOf(50, 100), content.distanciasDisponibles)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun cambiar_filtro_recalcula_serie_y_kpis_a_la_vez() = runTest(dispatcher) {
        val marcas = listOf(
            marca("a", Estilo.LIBRE, dist = 100, segundos = 70),
            marca("b", Estilo.ESPALDA, dist = 50, segundos = 40),
        )
        val vm = viewModel(marcas)

        vm.uiState.test {
            skipItems(2) // Loading + Content inicial (Todos/Todos)

            vm.onCambiarFiltroEstilo(Estilo.LIBRE)
            val filtrado = awaitItem() as MyStatsUiState.Content
            assertEquals(Estilo.LIBRE, filtrado.filtro.estilo)
            assertEquals(1, filtrado.serie.size)
            assertEquals(70.0, filtrado.serie.first().segundos)
            assertEquals(70_000, filtrado.resumen.mejorTiempo?.inWholeMilliseconds)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun filtro_sin_coincidencias_mantiene_distancias_disponibles() = runTest(dispatcher) {
        val marcas = listOf(marca("a", Estilo.LIBRE, dist = 100, segundos = 70))
        val vm = viewModel(marcas)

        vm.uiState.test {
            skipItems(2)

            vm.onCambiarFiltroEstilo(Estilo.MARIPOSA)
            val vacioPorFiltro = awaitItem() as MyStatsUiState.Content
            assertEquals(emptyList(), vacioPorFiltro.serie)
            assertEquals(null, vacioPorFiltro.resumen.mejorTiempo)
            // Sigue habiendo opciones reales: no es el vacío global.
            assertEquals(listOf(100), vacioPorFiltro.distanciasDisponibles)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun un_solo_punto_en_la_serie() = runTest(dispatcher) {
        val marcas = listOf(marca("a", Estilo.LIBRE, dist = 100, segundos = 70))

        viewModel(marcas).uiState.test {
            skipItems(1)
            val content = awaitItem() as MyStatsUiState.Content
            assertEquals(1, content.serie.size)
            assertTrue(content.resumen.mejorTiempo == content.resumen.promedio)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
