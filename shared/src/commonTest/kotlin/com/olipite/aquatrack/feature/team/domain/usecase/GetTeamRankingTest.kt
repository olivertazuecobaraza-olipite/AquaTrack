package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.FakeTeamRepository
import com.olipite.aquatrack.feature.team.MultiUserFakeTimesRepository
import com.olipite.aquatrack.feature.team.domain.model.TeamFilter
import com.olipite.aquatrack.feature.team.domain.model.TeamMember
import com.olipite.aquatrack.feature.team.domain.model.TeamRole
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.marca
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class GetTeamRankingTest {

    private val teamId = "team1"

    private fun member(id: String, showTimesToTeam: Boolean = true, appearInRanking: Boolean = true) = TeamMember(
        id = id,
        teamId = teamId,
        displayName = id,
        roles = setOf(TeamRole.SWIMMER),
        showTimesToTeam = showTimesToTeam,
        appearInRanking = appearInRanking,
    )

    @Test
    fun ordena_ascendente_y_excluye_por_privacidad_y_falta_de_marca() = runTest {
        val members = listOf(
            member("a"), // 70s en la modalidad
            member("b"), // 60s: mejor tiempo -> 1º
            member("c", showTimesToTeam = false), // excluido por privacidad
            member("d", appearInRanking = false), // excluido por privacidad
            member("e"), // sin marca en la modalidad -> excluido
        )
        val teamRepository = FakeTeamRepository(initialMembers = members)
        val timesRepository = MultiUserFakeTimesRepository().apply {
            seed("a", listOf(marca("a1", Estilo.LIBRE, 100, 70)))
            seed("b", listOf(marca("b1", Estilo.LIBRE, 100, 60)))
            seed("c", listOf(marca("c1", Estilo.LIBRE, 100, 50)))
            seed("d", listOf(marca("d1", Estilo.LIBRE, 100, 40)))
            seed("e", listOf(marca("e1", Estilo.ESPALDA, 100, 30))) // otra modalidad
        }
        val useCase = GetTeamRanking(teamRepository, timesRepository)

        val ranking = useCase(teamId, TeamFilter(Estilo.LIBRE, 100)).first()

        assertEquals(listOf("b", "a"), ranking.map { it.memberId })
        assertEquals(60.seconds, ranking[0].bestTime)
    }
}
