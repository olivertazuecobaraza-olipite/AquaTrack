package com.olipite.aquatrack.feature.times.presentation

import app.cash.turbine.test
import com.olipite.aquatrack.core.common.CurrentDateProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.olipite.aquatrack.core.common.TestDispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.usecase.DeleteMarca
import com.olipite.aquatrack.feature.times.domain.usecase.GetMyTimesDashboard
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class MyTimesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        // viewModelScope usa Dispatchers.Main; lo sustituimos por el de test.
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun dashboardUseCase(timesRepository: FakeTimesRepository) = GetMyTimesDashboard(
        sessionRepository = FakeSessionRepository(Session(userId = "u1")),
        timesRepository = timesRepository,
        profileRepository = FakeProfileRepository(),
        currentDateProvider = CurrentDateProvider { LocalDate(2026, 7, 8) },
    )

    private fun viewModel(marcas: List<Marca> = emptyList(), error: Throwable? = null): MyTimesViewModel {
        val timesRepository = FakeTimesRepository(marcas, error)
        return MyTimesViewModel(
            getMyTimesDashboard = dashboardUseCase(timesRepository),
            deleteMarca = DeleteMarca(timesRepository),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
    }

    @Test
    fun emite_loading_y_luego_content_con_marcas() = runTest(dispatcher) {
        val vm = viewModel(listOf(marca("a")))

        vm.uiState.test {
            assertIs<MyTimesUiState.Loading>(awaitItem())
            assertIs<MyTimesUiState.Content>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun emite_loading_y_luego_empty_sin_marcas() = runTest(dispatcher) {
        val vm = viewModel(emptyList())

        vm.uiState.test {
            assertIs<MyTimesUiState.Loading>(awaitItem())
            assertIs<MyTimesUiState.Empty>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun emite_error_si_falla_la_carga() = runTest(dispatcher) {
        val vm = viewModel(error = IllegalStateException("boom"))

        vm.uiState.test {
            assertIs<MyTimesUiState.Loading>(awaitItem())
            assertIs<MyTimesUiState.Error>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun eliminar_marca_hace_que_el_dashboard_pase_a_empty() = runTest(dispatcher) {
        val vm = viewModel(listOf(marca("a")))

        vm.uiState.test {
            assertIs<MyTimesUiState.Loading>(awaitItem())
            assertIs<MyTimesUiState.Content>(awaitItem())

            vm.onEliminarMarca("a")

            assertIs<MyTimesUiState.Empty>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
