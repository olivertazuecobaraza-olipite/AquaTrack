package com.olipite.aquatrack.feature.timer.domain.usecase

import com.olipite.aquatrack.core.common.CurrentDateProvider
import com.olipite.aquatrack.core.common.randomUuid
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import com.olipite.aquatrack.feature.timer.domain.model.SeleccionModalidad
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.time.Duration

/**
 * Crea y persiste una [Marca] a partir de una sesión de cronómetro completada
 * (docs/03_timer §4/§5, `guardarMarca`). Solo se invoca con `tiempoTotal > 0`
 * (regla `puedeGuardar`, verificada por el `ViewModel` antes de llamar).
 *
 * `largos` se fija al nº estructural de largos de la modalidad
 * (`distanciaMetros / longitudPiscina`), no al nº de veces que el nadador pulsó
 * "Largo": ese es el significado de [Marca.largos] definido en Fase 1 (una
 * propiedad de la modalidad, no un contador de interacción).
 */
class GuardarMarcaCronometrada(
    private val sessionRepository: SessionRepository,
    private val timesRepository: TimesRepository,
    private val currentDateProvider: CurrentDateProvider,
) {
    suspend operator fun invoke(modalidad: SeleccionModalidad, tiempoTotal: Duration): Marca {
        val session = sessionRepository.observeSession().filterNotNull().first()
        val marca = Marca(
            id = randomUuid(),
            estilo = modalidad.estilo,
            distanciaMetros = modalidad.distanciaMetros,
            largos = modalidad.largosObjetivo(),
            fecha = currentDateProvider.today(),
            tiempo = tiempoTotal,
            esPersonalBest = false, // derivado; lo recalcula el repositorio al guardar.
        )
        return timesRepository.guardarMarca(session.userId, marca)
    }
}
