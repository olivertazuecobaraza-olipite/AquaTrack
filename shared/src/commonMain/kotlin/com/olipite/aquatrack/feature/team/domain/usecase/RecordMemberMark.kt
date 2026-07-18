package com.olipite.aquatrack.feature.team.domain.usecase

import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import com.olipite.aquatrack.feature.timer.domain.model.DEFAULT_POOL_LENGTH_METERS
import kotlin.time.Duration

/**
 * Anota manualmente una marca para un integrante del equipo (docs/04_team §1,
 * resolución de alcance: sin cronómetro remoto para el roster local). Reutiliza
 * [TimesRepository] con `memberId` como `userId` (ver
 * [com.olipite.aquatrack.feature.team.domain.model.TeamMember.id]) — el mismo
 * mecanismo con el que `timer` (Fase 2) persiste marcas del propio usuario.
 */
class RecordMemberMark(
    private val timesRepository: TimesRepository,
    private val currentDateProvider: CurrentDateProvider,
) {
    suspend operator fun invoke(memberId: String, estilo: Estilo, distanciaMetros: Int, tiempo: Duration): Marca {
        val marca = Marca(
            id = randomUuid(),
            estilo = estilo,
            distanciaMetros = distanciaMetros,
            largos = distanciaMetros / DEFAULT_POOL_LENGTH_METERS,
            fecha = currentDateProvider.today(),
            tiempo = tiempo,
            esPersonalBest = false, // derivado; lo recalcula el repositorio al leer (Fase 1).
        )
        return timesRepository.guardarMarca(memberId, marca)
    }
}
