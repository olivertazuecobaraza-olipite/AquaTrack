package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.team.FakeTeamRepository
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AddTeamMemberTest {

    @Test
    fun anade_nadador_con_rol_swimmer_por_defecto() = runTest {
        val useCase = AddTeamMember(FakeTeamRepository())

        val result = useCase("team1", "Nueva Nadadora")

        val success = assertIs<AppResult.Success<TeamMember>>(result)
        assertEquals("Nueva Nadadora", success.data.displayName)
        assertEquals(setOf(TeamRole.SWIMMER), success.data.roles)
    }

    @Test
    fun nombre_vacio_falla() = runTest {
        val useCase = AddTeamMember(FakeTeamRepository())

        val result = useCase("team1", "   ")

        assertTrue(result is AppResult.Failure)
    }
}
