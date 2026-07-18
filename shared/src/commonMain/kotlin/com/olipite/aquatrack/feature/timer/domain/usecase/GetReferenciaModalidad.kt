package com.olipite.aquatrack.feature.timer.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.times.domain.model.ReferenciaModalidad
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import com.olipite.aquatrack.feature.timer.domain.model.SeleccionModalidad
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * Obtiene la referencia de rendimiento (PB + promedio) de la modalidad
 * seleccionada, para mostrarla como contexto mientras se cronometra
 * (docs/03_timer §5). El `userId` sale de la sesión local vigente.
 */
class GetReferenciaModalidad(
    private val sessionRepository: SessionRepository,
    private val timesRepository: TimesRepository,
) {
    suspend operator fun invoke(modalidad: SeleccionModalidad): ReferenciaModalidad {
        val session = sessionRepository.observeSession().filterNotNull().first()
        return timesRepository.getReferenciaModalidad(
            userId = session.userId,
            estilo = modalidad.estilo,
            distanciaMetros = modalidad.distanciaMetros,
        )
    }
}
