package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.team.teamMember
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CanViewTimeRecordsUseCaseTest {

    private val canView = CanViewTimeRecordsUseCase()

    @Test
    fun uno_mismo_siempre_tiene_acceso() {
        val user = teamMember("a", roles = setOf(TeamRole.SWIMMER), showTimesToTeam = false)
        assertTrue(canView(user, user))
    }

    @Test
    fun coach_tiene_acceso_total() {
        val coach = teamMember("coach", roles = setOf(TeamRole.COACH))
        val swimmer = teamMember("swimmer", showTimesToTeam = false)
        assertTrue(canView(coach, swimmer))
    }

    @Test
    fun owner_tiene_acceso_total() {
        val owner = teamMember("owner", roles = setOf(TeamRole.OWNER))
        val swimmer = teamMember("swimmer", showTimesToTeam = false)
        assertTrue(canView(owner, swimmer))
    }

    @Test
    fun companero_depende_de_showTimesToTeam_del_target() {
        val viewer = teamMember("viewer", roles = setOf(TeamRole.SWIMMER))
        val targetPublico = teamMember("target1", showTimesToTeam = true)
        val targetPrivado = teamMember("target2", showTimesToTeam = false)

        assertTrue(canView(viewer, targetPublico))
        assertFalse(canView(viewer, targetPrivado))
    }
}
