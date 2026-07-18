package com.olipite.aquatrack.feature.times.domain.usecase

import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository

/**
 * Elimina una marca propia (una intención de negocio por clase). Caso de uso
 * fino: delega en el repositorio. Lo usa `my_times`; el borrado de la marca
 * de un nadador del equipo pasa por su propia comprobación de rol
 * ([com.olipite.aquatrack.feature.team.domain.usecase.DeleteMemberMark]).
 */
class DeleteMarca(
    private val timesRepository: TimesRepository,
) {
    suspend operator fun invoke(id: String) = timesRepository.eliminarMarca(id)
}
