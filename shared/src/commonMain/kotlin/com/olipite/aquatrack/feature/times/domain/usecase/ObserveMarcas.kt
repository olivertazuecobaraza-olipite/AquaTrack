package com.olipite.aquatrack.feature.times.domain.usecase

import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Observa las marcas de un usuario (una intención de negocio por clase). Caso de
 * uso fino: delega en el repositorio, que ya las entrega ordenadas por fecha
 * descendente. Existe como punto de reutilización para stats / timer.
 */
class ObserveMarcas(
    private val timesRepository: TimesRepository,
) {
    operator fun invoke(userId: String): Flow<List<Marca>> =
        timesRepository.observeMarcas(userId)
}
