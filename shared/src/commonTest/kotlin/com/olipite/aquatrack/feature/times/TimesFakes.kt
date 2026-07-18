package com.olipite.aquatrack.feature.times

import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.auth.domain.repository.SessionRepository
import com.olipite.aquatrack.feature.times.data.mapper.PersonalBestCalculator
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.model.ReferenciaModalidad
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.seconds

/**
 * Fakes escritos a mano (stack.md §6, sin librerías de mocking) para los tests de
 * la feature times (y timer, que reutiliza el mismo `TimesRepository`). Las
 * interfaces de dominio hacen esto trivial.
 */
internal class FakeSessionRepository(session: Session?) : SessionRepository {
    private val flow = MutableStateFlow(session)
    override fun observeSession(): Flow<Session?> = flow
    override suspend fun getOrCreateGuest(): Session =
        error("no usado en estos tests")

    override suspend fun setTeamId(teamId: String?): AppResult<Session> {
        val updated = (flow.value ?: error("no hay sesión")).copy(teamId = teamId)
        flow.value = updated
        return AppResult.Success(updated)
    }
}

internal class FakeTimesRepository(
    marcas: List<Marca> = emptyList(),
    private val error: Throwable? = null,
) : TimesRepository {
    private val flow = MutableStateFlow(marcas)

    override fun observeMarcas(userId: String): Flow<List<Marca>> =
        if (error != null) flow { throw error } else flow

    override suspend fun guardarMarca(userId: String, marca: Marca): Marca {
        flow.value = flow.value + marca
        return PersonalBestCalculator.mark(flow.value).first { it.id == marca.id }
    }

    override suspend fun getReferenciaModalidad(
        userId: String,
        estilo: Estilo,
        distanciaMetros: Int,
    ): ReferenciaModalidad {
        val tiempos = flow.value
            .filter { it.estilo == estilo && it.distanciaMetros == distanciaMetros }
            .map { it.tiempo }
        return if (tiempos.isEmpty()) {
            ReferenciaModalidad(personalBest = null, promedio = null)
        } else {
            ReferenciaModalidad(
                personalBest = tiempos.min(),
                promedio = tiempos.reduce(kotlin.time.Duration::plus) / tiempos.size,
            )
        }
    }

    override suspend fun eliminarMarca(id: String) {
        flow.value = flow.value.filterNot { it.id == id }
    }
}

/** Constructor breve de [Marca] para los tests. */
internal fun marca(
    id: String,
    estilo: Estilo = Estilo.LIBRE,
    dist: Int = 100,
    segundos: Int = 60,
    fecha: LocalDate = LocalDate(2026, 7, 1),
) = Marca(
    id = id,
    estilo = estilo,
    distanciaMetros = dist,
    largos = dist / 25,
    fecha = fecha,
    tiempo = segundos.seconds,
    esPersonalBest = false,
)
