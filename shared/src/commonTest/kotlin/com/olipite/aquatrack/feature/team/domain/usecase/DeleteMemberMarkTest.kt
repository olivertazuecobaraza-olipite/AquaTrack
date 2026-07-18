package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.MultiUserFakeTimesRepository
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.team.teamMember
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DeleteMemberMarkTest {

    @Test
    fun owner_puede_eliminar_la_marca_de_un_nadador() = runTest {
        val timesRepository = MultiUserFakeTimesRepository()
        timesRepository.seed("nadador1", listOf(marca("m1", Estilo.LIBRE, 100, 60)))
        val deleteMemberMark = DeleteMemberMark(timesRepository)
        val owner = teamMember("owner", roles = setOf(TeamRole.OWNER))

        val result = deleteMemberMark(owner, "m1")

        assertIs<DeleteMemberMarkResult.Success>(result)
        assertEquals(emptyList(), timesRepository.observeMarcas("nadador1").first())
    }

    @Test
    fun coach_puede_eliminar_la_marca_de_un_nadador() = runTest {
        val timesRepository = MultiUserFakeTimesRepository()
        timesRepository.seed("nadador1", listOf(marca("m1", Estilo.LIBRE, 100, 60)))
        val deleteMemberMark = DeleteMemberMark(timesRepository)
        val coach = teamMember("coach", roles = setOf(TeamRole.COACH))

        val result = deleteMemberMark(coach, "m1")

        assertIs<DeleteMemberMarkResult.Success>(result)
    }

    @Test
    fun un_nadador_sin_rol_de_gestion_no_puede_eliminar() = runTest {
        val timesRepository = MultiUserFakeTimesRepository()
        timesRepository.seed("nadador1", listOf(marca("m1", Estilo.LIBRE, 100, 60)))
        val deleteMemberMark = DeleteMemberMark(timesRepository)
        val swimmer = teamMember("swimmer", roles = setOf(TeamRole.SWIMMER))

        val result = deleteMemberMark(swimmer, "m1")

        assertIs<DeleteMemberMarkResult.NotAuthorized>(result)
        assertEquals(1, timesRepository.observeMarcas("nadador1").first().size)
    }
}
