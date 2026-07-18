package com.olipite.aquatrack.feature.stats.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Observa las marcas del usuario de la sesión local vigente (docs/02_my_stats
 * §5). Mismo patrón de resolución de `userId` que
 * [com.olipite.aquatrack.feature.times.domain.usecase.GetMyTimesDashboard]:
 * ambas features combinan [SessionRepository] con [TimesRepository] de forma
 * independiente porque son intenciones de negocio distintas (dashboard vs.
 * estadísticas), no lógica duplicada.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveMarcasDeSesion(
    private val sessionRepository: SessionRepository,
    private val timesRepository: TimesRepository,
) {
    operator fun invoke(): Flow<List<Marca>> =
        sessionRepository.observeSession()
            .filterNotNull()
            .flatMapLatest { session -> timesRepository.observeMarcas(session.userId) }
}
