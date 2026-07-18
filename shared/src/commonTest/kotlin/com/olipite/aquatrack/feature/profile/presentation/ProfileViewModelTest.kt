package com.olipite.aquatrack.feature.profile.presentation

import app.cash.turbine.test
import com.olipite.aquatrack.core.common.TestDispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeGoalsRepository
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.profile.FakeSettingsRepository
import com.olipite.aquatrack.feature.profile.defaultTestProfile
import com.olipite.aquatrack.feature.profile.domain.model.ProfileSection
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.domain.usecase.ObserveProfileDashboard
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateProfile
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateSettings
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.FakeTimesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val dispatchers = TestDispatcherProvider(dispatcher)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        profileRepository: FakeProfileRepository = FakeProfileRepository(),
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
    ): ProfileViewModel {
        val sessionRepository = FakeSessionRepository(Session(userId = "u1"))
        val timesRepository = FakeTimesRepository()
        val goalsRepository = FakeGoalsRepository()
        return ProfileViewModel(
            observeProfileDashboard = ObserveProfileDashboard(
                sessionRepository, profileRepository, settingsRepository, goalsRepository, timesRepository,
            ),
            updateProfile = UpdateProfile(sessionRepository, profileRepository),
            updateSettings = UpdateSettings(sessionRepository, settingsRepository),
            dispatchers = dispatchers,
        )
    }

    @Test
    fun arranca_en_loading_y_luego_content_con_objetivos_vacio() = runTest(dispatcher) {
        viewModel().uiState.test {
            assertIs<ProfileUiState.Loading>(awaitItem())
            val content = awaitItem() as ProfileUiState.Content
            assertEquals("Nadador", content.user.fullName)
            assertEquals(emptyList(), content.goals) // siempre vacío en este alcance (docs §7.3)
            assertEquals(setOf(ProfileSection.OBJECTIVES), content.openSections)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun editar_perfil_precarga_y_cancelar_descarta() = runTest(dispatcher) {
        val vm = viewModel(profileRepository = FakeProfileRepository(defaultTestProfile(fullName = "Alex")))

        vm.uiState.test {
            skipItems(2)

            vm.onEditarPerfil()
            val editando = awaitItem() as ProfileUiState.Content
            assertTrue(editando.isEditing)
            assertEquals("Alex", editando.editName)

            vm.onEditNameChange("Nuevo Nombre")
            skipItems(1)

            vm.onCancelarEdicion()
            val cancelado = awaitItem() as ProfileUiState.Content
            assertFalse(cancelado.isEditing)
            assertEquals("Alex", cancelado.user.fullName) // no se persistió nada
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun guardar_edicion_valida_sale_de_edicion_y_persiste() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onEditarPerfil()
            skipItems(1)
            vm.onEditNameChange("Alejandro Vega")
            skipItems(1)
            vm.onEditUsernameChange("alexv")
            skipItems(1)

            vm.onGuardarEdicion()
            // El dashboard reactivo (perfil) y el estado local (isSaving/isEditing) se
            // actualizan por caminos distintos que convergen en emisiones separadas del
            // combine(); se espera a la emisión final estable en vez de contar una a una.
            var guardado = awaitItem() as ProfileUiState.Content
            while (guardado.isSaving || guardado.isEditing || guardado.user.fullName != "Alejandro Vega") {
                guardado = awaitItem() as ProfileUiState.Content
            }
            assertEquals("alexv", guardado.user.username)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun guardar_edicion_con_nombre_invalido_marca_error_y_no_sale_de_edicion() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onEditarPerfil()
            skipItems(1)
            vm.onEditNameChange("A")
            skipItems(1)

            vm.onGuardarEdicion()
            var conError = awaitItem() as ProfileUiState.Content
            while (conError.isSaving) {
                conError = awaitItem() as ProfileUiState.Content
            }
            assertTrue(conError.isEditing) // sigue en edición
            assertTrue(conError.editFullNameError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun toggle_section_pliega_y_despliega_independientemente() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)

            vm.onToggleSection(ProfileSection.NOTIFICATIONS)
            val conNotificaciones = awaitItem() as ProfileUiState.Content
            assertEquals(setOf(ProfileSection.OBJECTIVES, ProfileSection.NOTIFICATIONS), conNotificaciones.openSections)

            vm.onToggleSection(ProfileSection.OBJECTIVES)
            val sinObjetivos = awaitItem() as ProfileUiState.Content
            assertEquals(setOf(ProfileSection.NOTIFICATIONS), sinObjetivos.openSections)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun cambiar_ajuste_persiste_de_forma_optimista() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)

            vm.onToggleAppearInRanking(false)
            val actualizado = awaitItem() as ProfileUiState.Content
            assertFalse(actualizado.settings.appearInRanking)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun ajuste_que_falla_al_persistir_revierte_y_muestra_error() = runTest(dispatcher) {
        val vm = viewModel(
            settingsRepository = FakeSettingsRepository(UserSettings(), failNextUpdate = true),
        )

        vm.uiState.test {
            skipItems(2)

            vm.onToggleAppearInRanking(false)
            val conError = awaitItem() as ProfileUiState.Content
            // El repositorio nunca actualizó su StateFlow interno: el valor sigue siendo el original.
            assertTrue(conError.settings.appearInRanking)
            assertTrue(conError.settingsErrorVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
