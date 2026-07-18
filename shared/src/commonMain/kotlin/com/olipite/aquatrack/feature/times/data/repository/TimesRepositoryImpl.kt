package com.olipite.aquatrack.feature.times.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.core.database.AquaTrackDatabase
import com.olipite.aquatrack.feature.times.data.mapper.PersonalBestCalculator
import com.olipite.aquatrack.feature.times.data.mapper.toDomainOrNull
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.times.domain.model.Marca
import com.olipite.aquatrack.feature.times.domain.model.ReferenciaModalidad
import com.olipite.aquatrack.feature.times.domain.repository.TimesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Duration

/**
 * Implementación local del [TimesRepository] sobre SQLDelight (única BD del
 * proyecto). Expone las lecturas como `Flow` (fuente única de verdad,
 * arquitectura.md §5): cada cambio en la tabla reemite la lista mapeada a
 * dominio, con los Personal Best ya marcados. El dispatcher de E/S se inyecta
 * ([DispatcherProvider]) para no clavar `Dispatchers` (rules.md §2.5).
 */
internal class TimesRepositoryImpl(
    database: AquaTrackDatabase,
    private val dispatchers: DispatcherProvider,
) : TimesRepository {

    private val queries = database.marcaQueries

    override fun observeMarcas(userId: String): Flow<List<Marca>> =
        queries.selectByUser(userId)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> PersonalBestCalculator.mark(rows.mapNotNull { it.toDomainOrNull() }) }

    override suspend fun guardarMarca(userId: String, marca: Marca): Marca = withContext(dispatchers.io) {
        queries.insertMarca(
            id = marca.id,
            userId = userId,
            estilo = marca.estilo.name,
            distanciaMetros = marca.distanciaMetros.toLong(),
            largos = marca.largos.toLong(),
            fechaIso = marca.fecha.toString(),
            tiempoMillis = marca.tiempo.inWholeMilliseconds,
        )
        // El PB no se persiste (es derivado, ver mapper): se recalcula sobre el
        // conjunto completo de la modalidad para devolver la marca ya marcada.
        val todasLasDeLaModalidad = PersonalBestCalculator.mark(
            queries.selectByUser(userId).executeAsList().mapNotNull { it.toDomainOrNull() },
        )
        todasLasDeLaModalidad.first { it.id == marca.id }
    }

    override suspend fun eliminarMarca(id: String) {
        withContext(dispatchers.io) {
            queries.deleteById(id)
        }
    }

    override suspend fun getReferenciaModalidad(
        userId: String,
        estilo: Estilo,
        distanciaMetros: Int,
    ): ReferenciaModalidad = withContext(dispatchers.io) {
        val tiemposDeLaModalidad = queries.selectByUser(userId)
            .executeAsList()
            .asSequence()
            .mapNotNull { it.toDomainOrNull() }
            .filter { it.estilo == estilo && it.distanciaMetros == distanciaMetros }
            .map { it.tiempo }
            .toList()

        if (tiemposDeLaModalidad.isEmpty()) {
            ReferenciaModalidad(personalBest = null, promedio = null)
        } else {
            ReferenciaModalidad(
                personalBest = tiemposDeLaModalidad.min(),
                promedio = tiemposDeLaModalidad.reduce(Duration::plus) / tiemposDeLaModalidad.size,
            )
        }
    }
}
