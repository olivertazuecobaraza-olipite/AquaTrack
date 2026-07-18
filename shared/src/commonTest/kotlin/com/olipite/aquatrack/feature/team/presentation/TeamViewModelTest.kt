package com.olipite.aquatrack.feature.team.presentation

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.core.common.TestDispatcherProvider
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.profile.defaultTestProfile
import com.olipite.aquatrack.feature.team.FakeTeamRepository
import com.olipite.aquatrack.feature.team.MultiUserFakeTimesRepository
import com.olipite.aquatrack.feature.team.domain.model.TeamTab
import com.olipite.aquatrack.feature.team.domain.usecase.AddTeamMember
import com.olipite.aquatrack.feature.team.domain.usecase.CanViewTimeRecordsUseCase
import com.olipite.aquatrack.feature.team.domain.usecase.CreateTeam
import com.olipite.aquatrack.feature.team.domain.usecase.DeleteMemberMark
import com.olipite.aquatrack.feature.team.domain.usecase.GetTeamRanking
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembers
import com.olipite.aquatrack.feature.team.domain.usecase.ObserveTeamMembership
import com.olipite.aquatrack.feature.team.domain.usecase.RecordMemberMark
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.usecase.ObserveMarcas
import com.olipite.aquatrack.feature.times.marca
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class TeamViewModelTest {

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
        sessionRepository: FakeSessionRepository = FakeSessionRepository(Session(userId = "owner1")),
        teamRepository: FakeTeamRepository = FakeTeamRepository(),
        timesRepository: MultiUserFakeTimesRepository = MultiUserFakeTimesRepository(),
        profileRepository: FakeProfileRepository = FakeProfileRepository(defaultTestProfile(fullName = "Owner")),
    ): TeamViewModel {
        val fechaProvider = CurrentDateProvider { LocalDate(2026, 7, 9) }
        return TeamViewModel(
            observeTeamMembership = ObserveTeamMembership(sessionRepository, teamRepository),
            observeTeamMembers = ObserveTeamMembers(teamRepository),
            getTeamRanking = GetTeamRanking(teamRepository, timesRepository),
            observeMarcas = ObserveMarcas(timesRepository),
            createTeam = CreateTeam(sessionRepository, teamRepository, profileRepository),
            addTeamMember = AddTeamMember(teamRepository),
            recordMemberMark = RecordMemberMark(timesRepository, fechaProvider),
            canViewTimeRecords = CanViewTimeRecordsUseCase(),
            deleteMemberMark = DeleteMemberMark(timesRepository),
            dispatchers = dispatchers,
        )
    }

    @Test
    fun sin_equipo_muestra_NoTeam() = runTest(dispatcher) {
        viewModel().uiState.test {
            assertIs<TeamUiState.Loading>(awaitItem())
            val noTeam = awaitItem() as TeamUiState.NoTeam
            assertEquals("", noTeam.newTeamNameInput)
            assertFalse(noTeam.nameError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun crear_equipo_transiciona_a_panel_con_el_owner_en_el_roster() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2) // Loading + NoTeam

            vm.onNewTeamNameChange("Delfines FC")
            skipItems(1)
            vm.onCrearEquipo()

            var panel: TeamUiState.Panel? = null
            while (panel == null) {
                val item = awaitItem()
                if (item is TeamUiState.Panel) panel = item
            }
            assertEquals("Delfines FC", panel.team.name)
            assertEquals(1, panel.members.size)
            assertEquals("owner1", panel.members.first().id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun crear_equipo_con_nombre_vacio_marca_error_y_no_transiciona() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)

            vm.onCrearEquipo()
            var noTeam = awaitItem() as TeamUiState.NoTeam
            while (noTeam.isCreating) {
                noTeam = awaitItem() as TeamUiState.NoTeam
            }
            assertTrue(noTeam.nameError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun ReceiveTurbine<TeamUiState>.awaitPanel(): TeamUiState.Panel {
        var item = awaitItem()
        while (item !is TeamUiState.Panel) item = awaitItem()
        return item
    }

    @Test
    fun cambiar_pestana_se_refleja_en_el_estado() = runTest(dispatcher) {
        val sessionRepository = FakeSessionRepository(Session(userId = "owner1"))
        val teamRepository = FakeTeamRepository()
        val vm = viewModel(sessionRepository = sessionRepository, teamRepository = teamRepository)

        vm.uiState.test {
            skipItems(2)
            vm.onNewTeamNameChange("Delfines")
            skipItems(1)
            vm.onCrearEquipo()
            awaitPanel()

            vm.onCambiarPestaña(TeamTab.MEMBERS)
            val panel = awaitPanel()
            assertEquals(TeamTab.MEMBERS, panel.activeTab)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun anadir_integrante_aparece_en_el_roster() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onNewTeamNameChange("Delfines")
            skipItems(1)
            vm.onCrearEquipo()
            awaitPanel()

            vm.onNuevoIntegranteNombreChange("Nadadora Nueva")
            skipItems(1)
            vm.onAñadirIntegrante()

            var panel = awaitPanel()
            while (panel.members.size < 2) panel = awaitPanel()
            assertTrue(panel.members.any { it.displayName == "Nadadora Nueva" })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun anotar_tiempo_para_integrante_seleccionado_aparece_en_sus_marcas() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2)
            vm.onNewTeamNameChange("Delfines")
            skipItems(1)
            vm.onCrearEquipo()
            val panel = awaitPanel()
            val ownerId = panel.members.first().id

            vm.onSeleccionarIntegrante(ownerId)
            awaitPanel() // selección aplicada (marcas aún vacías)

            vm.onAnotarTiempo(Estilo.LIBRE, 100, 65.seconds)

            var conMarca = awaitPanel()
            while (conMarca.selectedMemberMarks.isEmpty()) conMarca = awaitPanel()
            assertEquals(1, conMarca.selectedMemberMarks.size)
            assertEquals(65.seconds, conMarca.selectedMemberMarks.first().tiempo)
            assertTrue(conMarca.canViewSelectedMember) // el owner siempre puede verse a sí mismo
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun cambiar_filtro_recalcula_el_ranking() = runTest(dispatcher) {
        val timesRepository = MultiUserFakeTimesRepository()
        val vm = viewModel(timesRepository = timesRepository)

        vm.uiState.test {
            skipItems(2)
            vm.onNewTeamNameChange("Delfines")
            skipItems(1)
            vm.onCrearEquipo()
            val panel = awaitPanel()
            val ownerId = panel.members.first().id

            timesRepository.seed(ownerId, listOf(marca("m1", Estilo.ESPALDA, 50, 30)))

            vm.onCambiarFiltroEstilo(Estilo.ESPALDA)
            skipItems(1)
            vm.onCambiarFiltroDistancia(50)

            var conRanking = awaitPanel()
            while (conRanking.ranking.isEmpty()) conRanking = awaitPanel()
            assertEquals(1, conRanking.ranking.size)
            assertEquals(ownerId, conRanking.ranking.first().memberId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun owner_puede_eliminar_la_marca_de_un_integrante() = runTest(dispatcher) {
        val vm = viewModel()

        vm.uiState.test {
            skipItems(2) // Loading + NoTeam
            vm.onNewTeamNameChange("Delfines")
            skipItems(1)
            vm.onCrearEquipo()
            val panel = awaitPanel()
            val ownerId = panel.members.first().id

            vm.onSeleccionarIntegrante(ownerId)
            awaitPanel() // selección aplicada (marcas aún vacías)

            vm.onAnotarTiempo(Estilo.LIBRE, 100, 65.seconds)
            var conMarca = awaitPanel()
            while (conMarca.selectedMemberMarks.isEmpty()) conMarca = awaitPanel()
            assertTrue(conMarca.canDeleteSelectedMemberMarks)
            val markId = conMarca.selectedMemberMarks.first().id

            vm.onEliminarMarcaIntegrante(markId)
            var sinMarca = awaitPanel()
            while (sinMarca.selectedMemberMarks.isNotEmpty()) sinMarca = awaitPanel()
            assertTrue(sinMarca.selectedMemberMarks.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
