package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.profile.defaultTestProfile
import com.olipite.aquatrack.feature.team.FakeTeamRepository
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CreateTeamTest {

    @Test
    fun crea_equipo_con_owner_con_los_tres_roles() = runTest {
        val sessionRepository = FakeSessionRepository(Session(userId = "u1"))
        val teamRepository = FakeTeamRepository()
        val useCase = CreateTeam(
            sessionRepository,
            teamRepository,
            FakeProfileRepository(defaultTestProfile(fullName = "Alex")),
        )

        val result = useCase("Delfines FC")

        val success = assertIs<CreateTeamResult.Success>(result)
        assertEquals("Delfines FC", success.team.name)
        assertEquals("u1", success.team.ownerId)

        val owner = teamRepository.observeMembers(success.team.id).first().first()
        assertEquals(setOf(TeamRole.OWNER, TeamRole.COACH, TeamRole.SWIMMER), owner.roles)
    }

    @Test
    fun nombre_vacio_es_invalido() = runTest {
        val useCase = CreateTeam(
            FakeSessionRepository(Session(userId = "u1")),
            FakeTeamRepository(),
            FakeProfileRepository(),
        )

        assertIs<CreateTeamResult.InvalidName>(useCase("   "))
    }

    @Test
    fun al_crear_fija_el_teamId_de_la_sesion() = runTest {
        val sessionRepository = FakeSessionRepository(Session(userId = "u1"))
        val useCase = CreateTeam(sessionRepository, FakeTeamRepository(), FakeProfileRepository())

        val result = useCase("Delfines FC") as CreateTeamResult.Success

        val session = sessionRepository.observeSession().first()
        assertEquals(result.team.id, session?.teamId)
    }
}
