package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.feature.team.domain.model.RankingEntry
import com.olipite.aquatrack.feature.team.domain.model.TeamFilter
import com.olipite.aquatrack.feature.team.domain.repository.TeamRepository
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Ranking del equipo para una modalidad (docs/04_team §2.3): excluye a quien
 * tenga `appearInRanking == false` o `showTimesToTeam == false`, o no tenga
 * marca en la modalidad del filtro; ordena ascendente por récord personal
 * (menor tiempo = 1º).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GetTeamRanking(
    private val teamRepository: TeamRepository,
    private val timesRepository: TimesRepository,
) {
    operator fun invoke(teamId: String, filtro: TeamFilter): Flow<List<RankingEntry>> =
        teamRepository.observeMembers(teamId).flatMapLatest { members ->
            val eligible = members.filter { it.appearInRanking && it.showTimesToTeam }

            if (eligible.isEmpty()) {
                flowOf(emptyList())
            } else {
                val bestTimePerMember = eligible.map { member ->
                    timesRepository.observeMarcas(member.id).map { marcas ->
                        val mejorTiempo = marcas
                            .filter { it.estilo == filtro.estilo && it.distanciaMetros == filtro.distanciaMetros }
                            .minOfOrNull { it.tiempo }
                        member to mejorTiempo
                    }
                }
                combine(bestTimePerMember) { entries ->
                    entries
                        .mapNotNull { (member, mejorTiempo) ->
                            mejorTiempo?.let { RankingEntry(member.id, member.displayName, it) }
                        }
                        .sortedBy { it.bestTime }
                }
            }
        }
}
